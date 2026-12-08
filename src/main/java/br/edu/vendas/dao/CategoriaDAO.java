package br.edu.vendas.dao;

import br.edu.vendas.model.Categoria;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Locale;

public class CategoriaDAO extends GenericDAO<Categoria> {

    private static final long serialVersionUID = 1L;
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    public CategoriaDAO() {
        super(Categoria.class);
    }

    /**
     * Todas as categorias numa única consulta, já com o pai carregado.
     * Como todas ficam no mesmo contexto de persistência, dá para montar a
     * árvore inteira em memória sem novas consultas.
     */
    public List<Categoria> listarTodas() {
        return em.createQuery(
                "select c from Categoria c left join fetch c.categoriaPai order by lower(c.nome)", Categoria.class)
                .getResultList();
    }

    @Override
    public List<Categoria> listar() {
        return listarTodas();
    }

    /** Busca a categoria já com o pai carregado (necessário para o formulário de edição). */
    @Override
    public Categoria buscarPorId(Long id) {
        if (id == null) {
            return null;
        }
        return em.createQuery(
                "select c from Categoria c left join fetch c.categoriaPai where c.id = :id", Categoria.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public long contarSubcategorias(Long categoriaId) {
        return em.createQuery("select count(c) from Categoria c where c.categoriaPai.id = :id", Long.class)
                .setParameter("id", categoriaId)
                .getSingleResult();
    }

    public long contarProdutos(Long categoriaId) {
        return em.createQuery("select count(p) from Produto p where p.categoria.id = :id", Long.class)
                .setParameter("id", categoriaId)
                .getSingleResult();
    }

    /**
     * Verifica se já existe uma categoria com o mesmo nome debaixo do mesmo pai
     * (ou entre as raízes, quando o pai é nulo).
     */
    public boolean existeNomeNoMesmoPai(String nome, Long paiId, Long idIgnorar) {
        StringBuilder jpql = new StringBuilder("select count(c) from Categoria c where lower(c.nome) = :nome");
        jpql.append(paiId == null ? " and c.categoriaPai is null" : " and c.categoriaPai.id = :pai");
        if (idIgnorar != null) {
            jpql.append(" and c.id <> :id");
        }
        TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class)
                .setParameter("nome", nome.trim().toLowerCase(PT_BR));
        if (paiId != null) {
            query.setParameter("pai", paiId);
        }
        if (idIgnorar != null) {
            query.setParameter("id", idIgnorar);
        }
        return query.getSingleResult() > 0;
    }
}
