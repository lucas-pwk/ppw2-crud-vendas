package br.edu.vendas.service;

import br.edu.vendas.dao.CategoriaDAO;
import br.edu.vendas.dao.MarcaDAO;
import br.edu.vendas.dao.ProdutoDAO;
import br.edu.vendas.model.Categoria;
import br.edu.vendas.model.Marca;
import br.edu.vendas.model.Produto;
import br.edu.vendas.util.Transacional;
import br.edu.vendas.util.exception.ErroSistemaException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.util.List;

/**
 * Regras de negócio de Produto:
 * - marca e categoria são obrigatórias e precisam existir;
 * - marca inativa não pode ser escolhida (um produto antigo pode continuar com ela);
 * - preço maior que zero e estoque maior ou igual a zero.
 */
@ApplicationScoped
public class ProdutoService implements GenericService<Produto> {

    private static final long serialVersionUID = 1L;

    @Inject
    private ProdutoDAO dao;

    @Inject
    private MarcaDAO marcaDAO;

    @Inject
    private CategoriaDAO categoriaDAO;

    @Override
    @Transacional
    public Produto salvar(Produto produto) throws ErroSistemaException {
        if (produto.getMarca() == null) {
            throw new ErroSistemaException("Selecione a marca do produto.");
        }
        if (produto.getCategoria() == null) {
            throw new ErroSistemaException("Selecione a categoria do produto.");
        }
        if (produto.getPreco() == null || produto.getPreco().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ErroSistemaException("O preço deve ser maior que zero.");
        }
        if (produto.getQuantidadeEstoque() == null || produto.getQuantidadeEstoque() < 0) {
            throw new ErroSistemaException("A quantidade em estoque não pode ser negativa.");
        }

        Marca marca = marcaDAO.buscarPorId(produto.getMarca().getId());
        if (marca == null) {
            throw new ErroSistemaException("A marca selecionada não existe mais.");
        }
        Categoria categoria = categoriaDAO.buscarPorId(produto.getCategoria().getId());
        if (categoria == null) {
            throw new ErroSistemaException("A categoria selecionada não existe mais.");
        }

        if (!marca.isAtiva()) {
            Produto gravado = produto.getId() == null ? null : dao.buscarPorId(produto.getId());
            boolean jaTinhaEssaMarca = gravado != null && marca.getId().equals(gravado.getMarca().getId());
            if (!jaTinhaEssaMarca) {
                throw new ErroSistemaException("A marca \"" + marca.getNome()
                        + "\" está inativa e não pode ser usada em produtos.");
            }
        }

        produto.setMarca(marca);
        produto.setCategoria(categoria);
        return dao.salvar(produto);
    }

    @Override
    @Transacional
    public String excluir(Produto produto) throws ErroSistemaException {
        Produto gerenciado = dao.buscarPorId(produto.getId());
        if (gerenciado == null) {
            throw new ErroSistemaException("O produto não existe mais. Atualize a lista.");
        }
        dao.remover(gerenciado);
        return "O produto \"" + gerenciado.getNome() + "\" foi excluído.";
    }

    @Override
    public List<Produto> listar() {
        return dao.listar();
    }

    @Override
    public Produto buscarPorId(Long id) {
        return dao.buscarPorId(id);
    }

    public long contar() {
        return dao.contar();
    }

    public long contarSemEstoque() {
        return dao.contarSemEstoque();
    }

    public BigDecimal valorTotalEstoque() {
        return dao.valorTotalEstoque();
    }
}
