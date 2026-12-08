package br.edu.vendas.dao;

import br.edu.vendas.model.EntidadeBase;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.io.Serializable;
import java.util.List;

/**
 * Operações básicas de acesso a dados com JPA.
 *
 * O EntityManager é injetado pelo CDI (um por requisição, ver util.EntityManagerProducer).
 * As transações são abertas pelos services ({@code @Transacional}), não aqui.
 */
public abstract class GenericDAO<E extends EntidadeBase> implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    protected EntityManager em;

    private final Class<E> classe;

    protected GenericDAO(Class<E> classe) {
        this.classe = classe;
    }

    /**
     * Insere ou atualiza. Usa sempre merge: o objeto da tela não é alterado,
     * então, se a transação falhar, ele continua válido para uma nova tentativa.
     */
    public E salvar(E entidade) {
        return em.merge(entidade);
    }

    public void remover(E entidade) {
        E gerenciada = em.find(classe, entidade.getId());
        if (gerenciada != null) {
            em.remove(gerenciada);
        }
    }

    public E buscarPorId(Long id) {
        if (id == null) {
            return null;
        }
        return em.find(classe, id);
    }

    public List<E> listar() {
        String jpql = "select e from " + classe.getSimpleName() + " e order by " + ordenacao();
        return em.createQuery(jpql, classe).getResultList();
    }

    public long contar() {
        String jpql = "select count(e) from " + classe.getSimpleName() + " e";
        return em.createQuery(jpql, Long.class).getSingleResult();
    }

    /** Ordenação padrão da listagem (alias "e"). */
    protected String ordenacao() {
        return "e.id";
    }
}
