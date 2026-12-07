package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.client.AgendamentoClient;
import com.jfcbxp.supervendedor.config.RedissonCodecFactory;
import com.jfcbxp.supervendedor.dto.request.AgendamentoRequest;
import com.jfcbxp.supervendedor.dto.response.AgendamentoResponse;
import com.jfcbxp.supervendedor.dto.response.TotalizadorAgendamentoResponse;
import com.jfcbxp.supervendedor.repository.AgendamentoRepository;
import com.jfcbxp.supervendedor.repository.TotalizadorAgendamentoRepository;
import com.jfcbxp.supervendedor.service.AgendamentoService;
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

@Service
@RequiredArgsConstructor
public class AgendamentoServiceImpl implements AgendamentoService {

    private static final String KEY_CACHE_AGENDAMENTO = "agendamento:";
    private static final String KEY_CACHE_TOTALIZADOR_AGENDAMENTO_DIARIO = "agendamento:totalizador:diario:";
    private static final String KEY_CACHE_TOTALIZADOR_AGENDAMENTO_MENSAL = "agendamento:totalizador:mensal:";
    private final AgendamentoRepository repository;
    private final TotalizadorAgendamentoRepository totalizadorRepository;
    private final RedissonReactiveClient redissonReactiveClient;
    private final ModelMapper mapper;
    private final AgendamentoClient client;

    @Override
    public Flux<AgendamentoResponse> buscarAgendamentos(String codigoVendedor) {
        var key = KEY_CACHE_AGENDAMENTO.concat(codigoVendedor);
        return getAgendamentoFromCache(key)
                .switchIfEmpty(
                    Mono.fromCallable(() -> repository.findByCodigoVendedorAndDataAgendamentoOrderByHoraInicial(codigoVendedor, LocalDate.now()))
                        .subscribeOn(Schedulers.boundedElastic())
                        .flatMapMany(Flux::fromIterable)
                        .flatMap(agendamento -> updateAgendamentoCache(key, mapper.map(agendamento, AgendamentoResponse.class)))
                );

    }

    @Override
    public Mono<TotalizadorAgendamentoResponse> buscarTotalizadorDiario(String codigoVendedor) {
        var key = KEY_CACHE_TOTALIZADOR_AGENDAMENTO_DIARIO.concat(codigoVendedor);
        return getTotalizadorFromCache(key)
                .switchIfEmpty(
                    Mono.fromCallable(() -> totalizadorRepository.totalizarByCodigoVendedorAndDataAgendamento(codigoVendedor, LocalDate.now(), LocalDate.now()))
                        .subscribeOn(Schedulers.boundedElastic())
                        .flatMap(totalizador -> {
                            if (totalizador == null) return Mono.empty();
                            return updateTotalizadorCache(key, mapper.map(totalizador, TotalizadorAgendamentoResponse.class));
                        })
                );
    }

    @Override
    public Mono<TotalizadorAgendamentoResponse> buscarTotalizadorMensal(String codigoVendedor) {
        var year = LocalDate.now().getYear();
        var month = LocalDate.now().getMonth();
        var key = KEY_CACHE_TOTALIZADOR_AGENDAMENTO_MENSAL.concat(codigoVendedor);
        return getTotalizadorFromCache(key)
                .switchIfEmpty(
                    Mono.fromCallable(() -> totalizadorRepository.totalizarByCodigoVendedorAndDataAgendamento(
                            codigoVendedor,
                            LocalDate.of(year, month, 1),
                            LocalDate.now()
                        ))
                        .subscribeOn(Schedulers.boundedElastic())
                        .flatMap(totalizador -> {
                            if (totalizador == null) return Mono.empty();
                            return updateTotalizadorCache(key, mapper.map(totalizador, TotalizadorAgendamentoResponse.class));
                        })
                );
    }

    @Override
    public Mono<Void> atualizar(AgendamentoRequest agendamento) {
        return client.atualizar(agendamento)
                .then(Mono.defer(() -> clearCache(agendamento.getCodigoVendedor())));
    }

    @Override
    public Mono<Void> cadastrar(AgendamentoRequest agendamento) {
        return client.cadastrar(agendamento)
                .then(Mono.defer(() -> clearCache(agendamento.getCodigoVendedor())));
    }

    @Override
    public Mono<Void> deletar(String codigoVendedor, Integer id) {

        return client.deletar(AgendamentoRequest.builder().id(id).build())
                .then(Mono.defer(() -> clearCache(codigoVendedor)));
    }


    private Mono<Void> clearCache(String codigoVendedor){
        return Mono.zip(
                redissonReactiveClient.getMap(KEY_CACHE_AGENDAMENTO.concat(codigoVendedor)).delete(),
        redissonReactiveClient.getMap(KEY_CACHE_TOTALIZADOR_AGENDAMENTO_DIARIO.concat(codigoVendedor)).delete(),
        redissonReactiveClient.getMap(KEY_CACHE_TOTALIZADOR_AGENDAMENTO_MENSAL.concat(codigoVendedor)).delete()
        ).then();

    }

    private Flux<AgendamentoResponse> getAgendamentoFromCache(String key) {

        RMapReactive<Integer,AgendamentoResponse> mapReactive = redissonReactiveClient
                .getMap(key, RedissonCodecFactory.forMap(Integer.class, AgendamentoResponse.class));
        return mapReactive.readAllValues().flux()
                .filter(agendamentos -> !agendamentos.isEmpty())
                .flatMap(agendamentos -> Flux.fromStream(agendamentos.stream()))
                .sort(Comparator.comparing(AgendamentoResponse::getHoraInicial));
    }


    private Mono<AgendamentoResponse> updateAgendamentoCache(String key, AgendamentoResponse agendamento) {
        RMapReactive<Integer,AgendamentoResponse> mapReactive = redissonReactiveClient
                .getMap(key, RedissonCodecFactory.forMap(Integer.class, AgendamentoResponse.class));
        return mapReactive.fastPut(agendamento.getId(),agendamento)
                .flatMap(result -> mapReactive.expire(Duration.ofHours(1L)).thenReturn(agendamento));

    }

    private Mono<TotalizadorAgendamentoResponse> getTotalizadorFromCache(String key) {
        RMapReactive<Integer,TotalizadorAgendamentoResponse> mapReactive = redissonReactiveClient
                .getMap(key, RedissonCodecFactory.forMap(Integer.class, TotalizadorAgendamentoResponse.class));
        return mapReactive.get(0);
    }


    private Mono<TotalizadorAgendamentoResponse> updateTotalizadorCache(String key, TotalizadorAgendamentoResponse totalizador) {
        RMapReactive<Integer,TotalizadorAgendamentoResponse> mapReactive = redissonReactiveClient
                .getMap(key, RedissonCodecFactory.forMap(Integer.class, TotalizadorAgendamentoResponse.class));
        return mapReactive.fastPut(0,totalizador)
                .flatMap(result -> mapReactive.expire(Duration.ofHours(1L)).thenReturn(totalizador));
    }


}
