package com.jfcbxp.supervendedor.repository;

public interface ProdutoCatalogProjection extends ProdutoBuscaProjection {
    String getPesquisa();
    Boolean getDisponivelOrcamento();
}
