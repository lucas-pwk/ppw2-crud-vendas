package br.edu.vendas.model;

import java.io.Serializable;

/**
 * Item do menu de seleção hierárquico de categorias.
 * O rótulo recebe "-- " para cada nível, por exemplo:
 * <pre>
 * Eletrônicos
 * -- Informática
 * -- -- Notebooks
 * </pre>
 */
public class CategoriaOpcao implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final String INDENTACAO = "-- ";

    private final Categoria categoria;
    private final int nivel;
    private final String rotulo;

    public CategoriaOpcao(Categoria categoria, int nivel) {
        this.categoria = categoria;
        this.nivel = nivel;
        this.rotulo = INDENTACAO.repeat(Math.max(0, nivel)) + categoria.getNome();
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public int getNivel() {
        return nivel;
    }

    public String getRotulo() {
        return rotulo;
    }
}
