package br.edu.vendas.dao;

import br.edu.vendas.model.Produto;
import java.math.BigDecimal;
import java.util.List;

public class ProdutoDAO extends GenericDAO<Produto> {

    private static final long serialVersionUID = 1L;

    public ProdutoDAO() {
        super(Produto.class);
    }

    /** Lista os produtos já com marca e categoria (evita uma consulta por linha da tabela). */
    @Override
    public List<Produto> listar() {
        return em.createQuery(
                "select p from Produto p join fetch p.marca join fetch p.categoria order by lower(p.nome)",
                Produto.class)
                .getResultList();
    }

    @Override
    public Produto buscarPorId(Long id) {
        if (id == null) {
            return null;
        }
        return em.createQuery(
                "select p from Produto p join fetch p.marca join fetch p.categoria where p.id = :id",
                Produto.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public long contarSemEstoque() {
        return em.createQuery("select count(p) from Produto p where p.quantidadeEstoque <= 0", Long.class)
                .getSingleResult();
    }

    /** Soma de preço × quantidade de todos os produtos. */
    public BigDecimal valorTotalEstoque() {
        Object total = em.createQuery("select sum(p.preco * p.quantidadeEstoque) from Produto p")
                .getSingleResult();
        return total == null ? BigDecimal.ZERO : new BigDecimal(total.toString());
    }
}
