package com.jfcbxp.supervendedor.service.catalog;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jfcbxp.supervendedor.repository.ClienteRepository;
import com.jfcbxp.supervendedor.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.redisson.api.RBucket;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.dao.DataAccessResourceFailureException;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogSnapshotServiceTest {
    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private RedissonClient redissonClient;

    @Mock
    private RLock refreshLock;

    @Mock
    private RBucket<String> snapshotBucket;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private CatalogSnapshotService service;

    @BeforeEach
    void setUp() {
        when(redissonClient.getLock(anyString())).thenReturn(refreshLock);
        when(refreshLock.tryLock()).thenReturn(true);
        when(refreshLock.isHeldByCurrentThread()).thenReturn(true);
        service = new CatalogSnapshotService(
                clienteRepository,
                produtoRepository,
                new ModelMapper(),
                redissonClient,
                objectMapper
        );
    }

    @Test
    void publishesCompleteSnapshotAsOneRedisValueAndCanRestoreIt() throws IOException {
        when(redissonClient.<String>getBucket(anyString(), same(StringCodec.INSTANCE))).thenReturn(snapshotBucket);
        when(produtoRepository.buscarTodosEstoquesParaCache()).thenReturn(List.of());
        when(produtoRepository.buscarTodosParaCache()).thenReturn(List.of());
        when(clienteRepository.findAll()).thenReturn(List.of());

        service.refreshDaily();

        ArgumentCaptor<String> snapshotJson = ArgumentCaptor.forClass(String.class);
        verify(snapshotBucket).set(snapshotJson.capture());
        verify(produtoRepository).buscarTodosParaCache();
        verify(clienteRepository).findAll();

        CatalogSnapshotService restoredService = new CatalogSnapshotService(
                clienteRepository,
                produtoRepository,
                new ModelMapper(),
                redissonClient,
                objectMapper
        );
        when(snapshotBucket.get()).thenReturn(snapshotJson.getValue());
        CatalogSnapshot restored = restoredService.getSnapshot().orElseThrow();
        assertTrue(restored.produtos().isEmpty());
        assertTrue(restored.clientes().isEmpty());
        assertEquals(service.getSnapshot().orElseThrow().carregadoEm(), restored.carregadoEm());
    }

    @Test
    void leavesRedisSnapshotUntouchedWhenDatabaseLoadFails() {
        when(produtoRepository.buscarTodosEstoquesParaCache())
                .thenThrow(new DataAccessResourceFailureException("SQL indisponível"));

        service.refreshDaily();

        verify(snapshotBucket, never()).set(anyString());
        verify(refreshLock).unlock();
    }
}
