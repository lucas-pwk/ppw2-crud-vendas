package br.edu.vendas.controller;

import br.edu.vendas.service.CategoriaService;
import br.edu.vendas.service.MarcaService;
import br.edu.vendas.service.ProdutoService;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.math.BigDecimal;

/** Números exibidos na página inicial. */
@Named
@RequestScoped
public class DashboardBean {

    @Inject
    private MarcaService marcaService;

    @Inject
    private CategoriaService categoriaService;

    @Inject
    private ProdutoService produtoService;

    private long marcasAtivas;
    private long categorias;
    private long produtos;
    private long produtosSemEstoque;
    private BigDecimal valorEstoque = BigDecimal.ZERO;
    private String erro;

    @PostConstruct
    public void carregar() {
        try {
            marcasAtivas = marcaService.contarAtivas();
            categorias = categoriaService.contar();
            produtos = produtoService.contar();
            produtosSemEstoque = produtoService.contarSemEstoque();
            valorEstoque = produtoService.valorTotalEstoque();
        } catch (RuntimeException ex) {
            System.getLogger(DashboardBean.class.getName()).log(System.Logger.Level.ERROR, "Erro ao carregar o painel", ex);
            erro = "Não foi possível consultar o banco de dados. Confira se o PostgreSQL está rodando e se os scripts da pasta /sql foram executados.";
        }
    }

    public long getMarcasAtivas() {
        return marcasAtivas;
    }

    public long getCategorias() {
        return categorias;
    }

    public long getProdutos() {
        return produtos;
    }

    public long getProdutosSemEstoque() {
        return produtosSemEstoque;
    }

    public BigDecimal getValorEstoque() {
        return valorEstoque;
    }

    public String getErro() {
        return erro;
    }
}
