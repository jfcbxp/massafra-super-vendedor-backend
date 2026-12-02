package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.client.OrcamentoClient;
import com.jfcbxp.supervendedor.domain.Meta;
import com.jfcbxp.supervendedor.dto.request.OrcamentoRequest;
import com.jfcbxp.supervendedor.dto.request.ProtheusOrcamentoRequest;
import com.jfcbxp.supervendedor.dto.response.OrcamentoResponse;
import com.jfcbxp.supervendedor.exeption.BusinessException;
import com.jfcbxp.supervendedor.repository.ClienteRepository;
import com.jfcbxp.supervendedor.repository.MetaRepository;
import com.jfcbxp.supervendedor.repository.ProdutoProjection;
import com.jfcbxp.supervendedor.repository.ProdutoRepository;
import com.jfcbxp.supervendedor.service.OrcamentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrcamentoServiceImpl implements OrcamentoService {
    private final ClienteRepository clienteRepository;
    private final MetaRepository metaRepository;
    private final ProdutoRepository produtoRepository;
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

        boolean codigoClienteInformado = request.getCodigoCliente() != null
                && !request.getCodigoCliente().isBlank();
        boolean lojaClienteInformada = request.getLojaCliente() != null
                && !request.getLojaCliente().isBlank();
        if (codigoClienteInformado != lojaClienteInformada) {
            throw new BusinessException("Informe o código e a loja do cliente selecionado.");
        }
        if (codigoClienteInformado
                && clienteRepository.findFirstByCodigoAndLoja(request.getCodigoCliente(), request.getLojaCliente()) == null) {
            throw new BusinessException("Cliente não encontrado ou indisponível.");
        }

        Set<String> codigosProduto = new HashSet<>();
        for (var item : request.getItens()) {
            String codigo = item.getCodigoProduto().trim();
            if (!codigosProduto.add(codigo)) {
                throw new BusinessException("Remova produtos duplicados antes de enviar o orçamento.");
            }
        }

        List<ProdutoProjection> produtos = produtoRepository.buscarPorCodigos(codigosProduto);
        Set<String> produtosEncontrados = new HashSet<>();
        for (ProdutoProjection produto : produtos) {
            produtosEncontrados.add(produto.getCodigo().trim());
        }
        if (produtosEncontrados.size() != codigosProduto.size()) {
            throw new BusinessException("Um ou mais produtos não estão disponíveis na tabela de preço 1.");
        }

        Meta meta = metaRepository.findByCodigoVendedorAndData(codigoVendedor, LocalDate.now(), LocalDate.now());
        if (meta == null || meta.getEmpresa() == null || meta.getEmpresa().isBlank()) {
            throw new BusinessException("Não foi possível determinar a filial do vendedor.");
        }

        return ProtheusOrcamentoRequest.builder()
                .empresa(meta.getEmpresa())
                .codigoVendedor(codigoVendedor)
                .codigoCliente(request.getCodigoCliente())
                .lojaCliente(request.getLojaCliente())
                .itens(request.getItens())
                .build();
    }
}
