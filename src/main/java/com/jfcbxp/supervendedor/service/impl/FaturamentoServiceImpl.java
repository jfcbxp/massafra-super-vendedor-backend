package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.config.RedissonCodecFactory;
import com.jfcbxp.supervendedor.dto.response.FaturamentoProgressResponse;
import com.jfcbxp.supervendedor.dto.response.FaturamentoResponse;
import com.jfcbxp.supervendedor.dto.response.TotalizadorFaturamentoResponse;
import com.jfcbxp.supervendedor.repository.FaturamentoRepository;
import com.jfcbxp.supervendedor.service.FaturamentoService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.redisson.api.RMapReactive;
import org.redisson.api.RedissonReactiveClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FaturamentoServiceImpl implements FaturamentoService {

    private static final String KEY_CACHE_FATURAMENTO = "faturamento:";
    private static final String KEY_CACHE_FATURAMENTO_PROGRESSO = "faturamento:progresso:";
    private static final String KEY_CACHE_TOTALIZADOR_FATURAMENTO_DIARIO = "faturamento:totalizador:diario:";
    private static final String KEY_CACHE_TOTALIZADOR_FATURAMENTO_MENSAL = "faturamento:totalizador:mensal:";
    private static final Duration CACHE_TTL = Duration.ofHours(6);
    private final FaturamentoRepository repository;
    private final RedissonReactiveClient redissonReactiveClient;
    private final ModelMapper mapper;

    @Override
    public Flux<FaturamentoResponse> buscarFaturamento(String codigoVendedor, LocalDate emissao, String empresa) {
        var key = KEY_CACHE_FATURAMENTO.concat(codigoVendedor).concat(":").concat(empresa).concat(":").concat(emissao.toString());
        return getFaturamentoFromCache(key)
                .switchIfEmpty(
                    Mono.fromCallable(() -> repository.findByCodigoVendedorAndEmissaoAndEmpresa(codigoVendedor, emissao, empresa))
                        .subscribeOn(Schedulers.boundedElastic())
                        .flatMapMany(Flux::fromIterable)
                        .flatMap(faturamento -> updateFaturamentoCache(key, mapper.map(faturamento, FaturamentoResponse.class)))
                );

    }

    @Override
    public Flux<FaturamentoProgressResponse> buscarProgresso(String codigoVendedor, String empresa) {
        var key = KEY_CACHE_FATURAMENTO_PROGRESSO.concat(codigoVendedor)
                .concat(":")
                .concat(empresa)
                .concat(":")
                .concat(LocalDate.now().withDayOfMonth(1).toString());
        return getFaturamentoProgressoFromCache(key)
                .switchIfEmpty(
                    getFaturamentoProgressoFromSource(key, codigoVendedor, empresa)
                        .map(progresso -> {
                            progresso.setSelected(progresso.getPeriodo().isEqual(LocalDate.now()));
                            return progresso;
                        })
                );
    }

    @Override
    public Mono<TotalizadorFaturamentoResponse> buscarTotalizadorDiario(String codigoVendedor, LocalDate emissao, String empresa) {
        var date = Objects.isNull(emissao) ? LocalDate.now() : emissao;
        var key = KEY_CACHE_TOTALIZADOR_FATURAMENTO_DIARIO.concat(codigoVendedor).concat(":").concat(empresa).concat(":").concat(date.toString());
        return getTotalizadorFromCache(key)
                .switchIfEmpty(
                    Mono.fromCallable(() -> repository.totalizarByCodigoVendedorAndEmissao(codigoVendedor, empresa, date, date))
                        .subscribeOn(Schedulers.boundedElastic())
                        .flatMap(projection -> {
                            if (projection == null) return Mono.empty();
                            var response = new TotalizadorFaturamentoResponse();
                            response.setQtd(projection.getQtd());
                            response.setTotal(projection.getTotal());
                            response.setCredito(projection.getCredito());
                            return updateTotalizadorCache(key, response);
                        })
                );
    }

    @Override
    public Mono<TotalizadorFaturamentoResponse> buscarTotalizadorMensal(String codigoVendedor, String empresa) {
        var year = LocalDate.now().getYear();
        var month = LocalDate.now().getMonth();
        var key = KEY_CACHE_TOTALIZADOR_FATURAMENTO_MENSAL.concat(codigoVendedor)
                .concat(":")
                .concat(empresa)
                .concat(":")
                .concat(LocalDate.now().withDayOfMonth(1).toString());
        return getTotalizadorFromCache(key)
                .switchIfEmpty(
                    Mono.fromCallable(() -> repository.totalizarByCodigoVendedorAndEmissao(
                            codigoVendedor, empresa,
                            LocalDate.of(year, month, 1),
                            LocalDate.now()
                        ))
                        .subscribeOn(Schedulers.boundedElastic())
                        .flatMap(projection -> {
                            if (projection == null) return Mono.empty();
                            var response = new TotalizadorFaturamentoResponse();
                            response.setQtd(projection.getQtd());
                            response.setTotal(projection.getTotal());
                            response.setCredito(projection.getCredito());
                            return updateTotalizadorCache(key, response);
                        })
                );
    }


    private Flux<FaturamentoResponse> getFaturamentoFromCache(String key) {

        RMapReactive<Integer,FaturamentoResponse> mapReactive = redissonReactiveClient
                .getMap(key, RedissonCodecFactory.forMap(Integer.class, FaturamentoResponse.class));
        return mapReactive.readAllValues().flux()
                .filter(faturamento -> !faturamento.isEmpty())
                .flatMap(faturamento -> Flux.fromStream(faturamento.stream()));
    }


    private Mono<FaturamentoResponse> updateFaturamentoCache(String key, FaturamentoResponse faturamento) {
        RMapReactive<Integer,FaturamentoResponse> mapReactive = redissonReactiveClient
                .getMap(key, RedissonCodecFactory.forMap(Integer.class, FaturamentoResponse.class));
        return mapReactive.fastPut(faturamento.getId(),faturamento)
                .flatMap(result -> mapReactive.expire(CACHE_TTL).thenReturn(faturamento));

    }

    private Flux<FaturamentoProgressResponse> getFaturamentoProgressoFromSource(
            String key, String codigoVendedor, String empresa) {
        var year = LocalDate.now().getYear();
        var month = LocalDate.now().getMonth();
        return Mono.fromCallable(() -> repository.contarByCodigoVendedorAndEmissao(
                        codigoVendedor, empresa,
                        LocalDate.of(year, month, 1),
                        LocalDate.of(year, month, LocalDate.now().getDayOfMonth())
                ))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable)
                .map(projection -> {
                    FaturamentoProgressResponse dto = new FaturamentoProgressResponse();
                    dto.setPeriodo(projection.getPeriodo());
                    dto.setTotal(projection.getTotal());
                    return dto;
                })
                .flatMap(faturamento -> updateFaturamentoProgressoCache(key, faturamento))
                .sort(Comparator.comparing(FaturamentoProgressResponse::getPeriodo));
    }

    private Flux<FaturamentoProgressResponse> getFaturamentoProgressoFromCache(String key) {

        RMapReactive<Integer,FaturamentoProgressResponse> mapReactive = redissonReactiveClient
                .getMap(key, RedissonCodecFactory.forMap(Integer.class, FaturamentoProgressResponse.class));
        return mapReactive.readAllValues().flux()
                .filter(faturamento -> !faturamento.isEmpty())
                .flatMap(faturamento -> Flux.fromStream(faturamento.stream()));
    }


    private Mono<FaturamentoProgressResponse> updateFaturamentoProgressoCache(String key, FaturamentoProgressResponse faturamento) {
        RMapReactive<Integer,FaturamentoProgressResponse> mapReactive = redissonReactiveClient
                .getMap(key, RedissonCodecFactory.forMap(Integer.class, FaturamentoProgressResponse.class));
        return mapReactive.fastPut(faturamento.getPeriodo().getDayOfMonth(),faturamento)
                .flatMap(result -> mapReactive.expire(CACHE_TTL).thenReturn(faturamento));

    }

    private Mono<TotalizadorFaturamentoResponse> getTotalizadorFromCache(String key) {
        RMapReactive<Integer,TotalizadorFaturamentoResponse> mapReactive = redissonReactiveClient
                .getMap(key, RedissonCodecFactory.forMap(Integer.class, TotalizadorFaturamentoResponse.class));
        return mapReactive.get(0);
    }


    private Mono<TotalizadorFaturamentoResponse> updateTotalizadorCache(String key, TotalizadorFaturamentoResponse totalizador) {
        RMapReactive<Integer,TotalizadorFaturamentoResponse> mapReactive = redissonReactiveClient
                .getMap(key, RedissonCodecFactory.forMap(Integer.class, TotalizadorFaturamentoResponse.class));
        return mapReactive.fastPut(0,totalizador)
                .flatMap(result -> mapReactive.expire(CACHE_TTL).thenReturn(totalizador));
    }

}
