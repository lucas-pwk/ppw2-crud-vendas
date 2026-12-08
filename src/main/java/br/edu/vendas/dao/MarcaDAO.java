package br.edu.vendas.dao;

import br.edu.vendas.model.Marca;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Locale;

public class MarcaDAO extends GenericDAO<Marca> {

    private static final long serialVersionUID = 1L;
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    public MarcaDAO() {
        super(Marca.class);
    }

    @Override
    protected String ordenacao() {
        return "lower(e.nome)";
    }

    public List<Marca> listarAtivas() {
        return em.createQuery("select m from Marca m where m.ativo = true order by lower(m.nome)", Marca.class)
                .getResultList();
    }

    /**
     * Verifica se já existe marca com o nome informado, sem diferenciar maiúsculas.
     *
     * @param idIgnorar id da própria marca (na edição) ou null (na inclusão)
     */
    public boolean existeNome(String nome, Long idIgnorar) {
        String jpql = "select count(m) from Marca m where lower(m.nome) = :nome";
        if (idIgnorar != null) {
            jpql += " and m.id <> :id";
        }
        TypedQuery<Long> query = em.createQuery(jpql, Long.class)
                .setParameter("nome", nome.trim().toLowerCase(PT_BR));
        if (idIgnorar != null) {
            query.setParameter("id", idIgnorar);
        }
        return query.getSingleResult() > 0;
    }

    public long contarProdutos(Long marcaId) {
        return em.createQuery("select count(p) from Produto p where p.marca.id = :id", Long.class)
                .setParameter("id", marcaId)
                .getSingleResult();
    }

    public long contarAtivas() {
        return em.createQuery("select count(m) from Marca m where m.ativo = true", Long.class)
                .getSingleResult();
    }
}
