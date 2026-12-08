package br.edu.vendas.util;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.io.Serializable;

/**
 * Controle de transação para métodos anotados com {@link Transacional}.
 *
 * Abre a transação antes do método, faz commit se ele terminar normalmente e
 * rollback se lançar qualquer exceção (inclusive as de regra de negócio).
 * Se já existir uma transação ativa (um service chamando outro), apenas participa dela.
 */
@Transacional
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class TransacionalInterceptor implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private EntityManager em;

    @AroundInvoke
    public Object executar(InvocationContext contexto) throws Exception {
        EntityTransaction tx = em.getTransaction();
        if (tx.isActive()) {
            return contexto.proceed();
        }
        tx.begin();
        try {
            Object resultado = contexto.proceed();
            tx.commit();
            return resultado;
        } catch (Exception ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            // Após um rollback o contexto de persistência pode ter objetos inconsistentes
            em.clear();
            throw ex;
        }
    }
}
