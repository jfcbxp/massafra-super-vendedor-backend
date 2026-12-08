package com.jfcbxp.supervendedor.service.catalog;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jfcbxp.supervendedor.dto.response.ClienteResponse;
import com.jfcbxp.supervendedor.dto.response.EstoqueProdutoResponse;
import com.jfcbxp.supervendedor.repository.ClienteRepository;
import com.jfcbxp.supervendedor.repository.ProdutoCatalogProjection;
import com.jfcbxp.supervendedor.repository.ProdutoEstoqueProjection;
import com.jfcbxp.supervendedor.repository.ProdutoRepository;
import com.jfcbxp.supervendedor.service.mapper.ProdutoResponseMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.redisson.api.RBucket;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.redisson.client.RedisException;
import org.redisson.client.codec.StringCodec;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CatalogSnapshotService {
    private static final String SNAPSHOT_KEY = "catalogo:produtos-clientes:snapshot:v1";
    private static final String REFRESH_LOCK_KEY = "catalogo:produtos-clientes:refresh-lock";
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final ModelMapper modelMapper;
    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;
    private final AtomicReference<CatalogSnapshot> currentSnapshot = new AtomicReference<>();

    public Optional<CatalogSnapshot> getSnapshot() {
        CatalogSnapshot current = currentSnapshot.get();
        if (current != null) {
            return Optional.of(current);
        }

        String cachedJson = bucket().get();
        if (cachedJson == null || cachedJson.isBlank()) {
            return Optional.empty();
        }

        try {
            CatalogSnapshot restored = objectMapper.readValue(cachedJson, CatalogSnapshot.class);
            currentSnapshot.compareAndSet(null, restored);
            return Optional.ofNullable(currentSnapshot.get());
        } catch (IOException exception) {
            throw new IllegalStateException("Não foi possível ler o snapshot de produtos e clientes do Redis.", exception);
        }
    }

    @Scheduled(cron = "0 0 6 * * *", zone = "America/Sao_Paulo")
    public void refreshDaily() {
        RLock refreshLock = redissonClient.getLock(REFRESH_LOCK_KEY);
        if (!refreshLock.tryLock()) {
            log.info("Carga diária de produtos e clientes ignorada; outra instância já está atualizando o snapshot.");
            return;
        }

        try {
            CatalogSnapshot snapshot = loadFromDatabase();
            String snapshotJson = objectMapper.writeValueAsString(snapshot);
            bucket().set(snapshotJson);
            currentSnapshot.set(snapshot);
            log.info(
                    "Snapshot de produtos e clientes atualizado: {} produtos e {} clientes em {}.",
                    snapshot.produtos().size(),
                    snapshot.clientes().size(),
                    snapshot.carregadoEm()
            );
        } catch (DataAccessException | RedisException | JsonProcessingException exception) {
            log.error("Falha ao atualizar o snapshot; o último snapshot válido foi preservado.", exception);
        } finally {
            if (refreshLock.isHeldByCurrentThread()) {
                refreshLock.unlock();
            }
        }
    }

    private CatalogSnapshot loadFromDatabase() {
        List<ProdutoEstoqueProjection> inventory = produtoRepository.buscarTodosEstoquesParaCache();
        Map<String, List<EstoqueProdutoResponse>> inventoryByProduct = inventory.stream()
                .collect(Collectors.groupingBy(
                        item -> ProdutoResponseMapper.trimOrEmpty(item.getCodigo()),
                        Collectors.mapping(ProdutoResponseMapper::toResponse, Collectors.toList())
                ));

        List<CatalogSnapshot.CachedProduct> products = produtoRepository.buscarTodosParaCache().stream()
                .map(product -> new CatalogSnapshot.CachedProduct(
                        ProdutoResponseMapper.toResponse(
                                product,
                                inventoryByProduct.getOrDefault(
                                        ProdutoResponseMapper.trimOrEmpty(product.getCodigo()),
                                        List.of()
                                )
                        ),
                        ProdutoResponseMapper.trimOrEmpty(product.getPesquisa()).toLowerCase(Locale.ROOT),
                        Boolean.TRUE.equals(product.getDisponivelOrcamento())
                ))
                .toList();

        List<ClienteResponse> customers = clienteRepository.findAll().stream()
                .map(customer -> modelMapper.map(customer, ClienteResponse.class))
                .sorted(Comparator.comparing(
                        customer -> customer.getNome() == null ? "" : customer.getNome(),
                        String.CASE_INSENSITIVE_ORDER
                ))
                .toList();

        return new CatalogSnapshot(products, customers, Instant.now());
    }

    private RBucket<String> bucket() {
        return redissonClient.getBucket(SNAPSHOT_KEY, StringCodec.INSTANCE);
    }
}
