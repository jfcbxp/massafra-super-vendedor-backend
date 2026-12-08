package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.client.OrcamentoClient;
import com.jfcbxp.supervendedor.dto.request.OrcamentoItemRequest;
import com.jfcbxp.supervendedor.dto.request.OrcamentoRequest;
import com.jfcbxp.supervendedor.dto.request.ProtheusOrcamentoRequest;
import com.jfcbxp.supervendedor.dto.response.OrcamentoResponse;
import com.jfcbxp.supervendedor.exeption.BusinessException;
import com.jfcbxp.supervendedor.service.catalog.CatalogSnapshot;
import com.jfcbxp.supervendedor.service.catalog.CatalogSnapshotService;
import com.jfcbxp.supervendedor.repository.ClienteRepository;
import com.jfcbxp.supervendedor.repository.ProdutoProjection;
import com.jfcbxp.supervendedor.repository.ProdutoRepository;
import com.jfcbxp.supervendedor.service.OrcamentoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrcamentoServiceImpl implements OrcamentoService {
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final CatalogSnapshotService catalogSnapshotService;
    private final OrcamentoClient client;

    @Override
    public Mono<OrcamentoResponse> criar(String codigoVendedor, OrcamentoRequest request) {
        return Mono.fromCallable(() -> prepararRequest(codigoVendedor, request))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(client::criar)
                .switchIfEmpty(Mono.error(new BusinessException("O Protheus não retornou o resultado do orçamento.")))
                .flatMap(response -> {
                    if (!response.isSucesso() || response.getNumero() == null || response.getNumero().isBlank()) {
                        String mensagem = response.getMensagem() == null || response.getMensagem().isBlank()
                                ? "O Protheus não confirmou a criação do orçamento."
                                : response.getMensagem();
                        return Mono.error(new BusinessException(mensagem));
                    }
                    return Mono.just(response);
                });
    }

    private ProtheusOrcamentoRequest prepararRequest(String codigoVendedor, OrcamentoRequest request) {
        if (codigoVendedor == null || codigoVendedor.isBlank()) {
            throw new BusinessException("Vendedor autenticado não identificado.");
        }

        String empresa = request.getEmpresa() == null ? "" : request.getEmpresa().trim();
        if (!empresa.equals("01") && !empresa.equals("08")) {
            throw new BusinessException("Selecione uma filial válida para criar o orçamento.");
        }

        boolean codigoClienteInformado = request.getCodigoCliente() != null
                && !request.getCodigoCliente().isBlank();
        boolean lojaClienteInformada = request.getLojaCliente() != null
                && !request.getLojaCliente().isBlank();
        if (codigoClienteInformado != lojaClienteInformada) {
            throw new BusinessException("Informe o código e a loja do cliente selecionado.");
        }

        Set<String> codigosProduto = new HashSet<>();
        for (var item : request.getItens()) {
            String codigo = item.getCodigoProduto().trim();
            if (!codigosProduto.add(codigo)) {
                throw new BusinessException("Remova produtos duplicados antes de enviar o orçamento.");
            }
        }

        try {
            if (codigoClienteInformado
                    && clienteRepository.findFirstByCodigoAndLoja(
                    request.getCodigoCliente(),
                    request.getLojaCliente()
            ) == null) {
                throw new BusinessException("Cliente não encontrado ou indisponível.");
            }

            List<ProdutoProjection> products = produtoRepository.buscarPorCodigos(codigosProduto);
            Map<String, BigDecimal> saleFactors = new HashMap<>();
            for (ProdutoProjection product : products) {
                saleFactors.putIfAbsent(product.getCodigo().trim(), product.getFatorVenda());
            }
            if (!saleFactors.keySet().containsAll(codigosProduto)) {
                throw new BusinessException("Um ou mais produtos não estão disponíveis na tabela de preço 1.");
            }
            return buildRequest(codigoVendedor, empresa, request, saleFactors);
        } catch (DataAccessException databaseError) {
            CatalogSnapshot snapshot = catalogSnapshotService.getSnapshot().orElseThrow(() -> databaseError);
            log.warn("Validação do orçamento indisponível no SQL; usando o snapshot de {}.", snapshot.carregadoEm());
            validateCustomerInSnapshot(snapshot, request, codigoClienteInformado);

            Map<String, BigDecimal> saleFactors = new HashMap<>();
            for (CatalogSnapshot.CachedProduct product : snapshot.produtos()) {
                String code = product.produto().getCodigo().trim();
                if (product.disponivelOrcamento() && codigosProduto.contains(code)) {
                    saleFactors.putIfAbsent(code, product.produto().getFatorVenda());
                }
            }
            if (!saleFactors.keySet().containsAll(codigosProduto)) {
                throw new BusinessException("Um ou mais produtos não estão disponíveis na tabela de preço 1.");
            }
            return buildRequest(codigoVendedor, empresa, request, saleFactors);
        }
    }

    private void validateCustomerInSnapshot(
            CatalogSnapshot snapshot,
            OrcamentoRequest request,
            boolean codigoClienteInformado
    ) {
        if (codigoClienteInformado && snapshot.clientes().stream().noneMatch(cliente ->
                request.getCodigoCliente().equals(cliente.getCodigo())
                        && request.getLojaCliente().equals(cliente.getLoja())
        )) {
            throw new BusinessException("Cliente não encontrado ou indisponível.");
        }
    }

    private ProtheusOrcamentoRequest buildRequest(
            String codigoVendedor,
            String empresa,
            OrcamentoRequest request,
            Map<String, BigDecimal> saleFactors
    ) {
        List<OrcamentoItemRequest> itensNormalizados = request.getItens().stream()
                .map(item -> {
                    String codigo = item.getCodigoProduto().trim();
                    return OrcamentoItemRequest.builder()
                            .codigoProduto(codigo)
                            .quantidade(normalizeSaleQuantity(item.getQuantidade(), saleFactors.get(codigo)))
                            .build();
                })
                .toList();

        return ProtheusOrcamentoRequest.builder()
                .empresa(empresa)
                .codigoVendedor(codigoVendedor)
                .codigoCliente(request.getCodigoCliente())
                .lojaCliente(request.getLojaCliente())
                .itens(itensNormalizados)
                .build();
    }

    private static BigDecimal normalizeSaleQuantity(BigDecimal requested, BigDecimal saleLot) {
        if (saleLot == null || saleLot.signum() <= 0) {
            return requested;
        }

        BigDecimal lotCount = requested.divide(saleLot, 0, RoundingMode.CEILING);
        return saleLot.multiply(lotCount);
    }
}
