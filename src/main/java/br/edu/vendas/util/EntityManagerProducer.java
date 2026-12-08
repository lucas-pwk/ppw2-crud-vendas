package br.edu.vendas.util;

import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

/**
 * Fábrica de EntityManager para o CDI.
 *
 * Existe uma única EntityManagerFactory na aplicação (cara de criar) e um
 * EntityManager por requisição HTTP, fechado automaticamente no fim dela.
 * Assim os DAOs só precisam de {@code @Inject EntityManager em}.
 */
@ApplicationScoped
public class EntityManagerProducer {

    public static final String UNIDADE_PERSISTENCIA = "vendasPU";

    private EntityManagerFactory factory;

    private synchronized EntityManagerFactory getFactory() {
        if (factory == null) {
            factory = Persistence.createEntityManagerFactory(UNIDADE_PERSISTENCIA, configuracaoDoAmbiente());
        }
        return factory;
    }

    @Produces
    @RequestScoped
    public EntityManager criarEntityManager() {
        return getFactory().createEntityManager();
    }

    public void fecharEntityManager(@Disposes EntityManager em) {
        if (em.isOpen()) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }

    @PreDestroy
    public void encerrar() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }

    /**
     * Permite apontar para outro banco sem editar o persistence.xml.
     * Ordem de prioridade: propriedade de sistema (-Dvendas.db.url=...) e depois variável de ambiente.
     */
    private Map<String, Object> configuracaoDoAmbiente() {
        Map<String, Object> props = new HashMap<>();
        copiar(props, "jakarta.persistence.jdbc.url", "vendas.db.url", "VENDAS_DB_URL");
        copiar(props, "jakarta.persistence.jdbc.user", "vendas.db.user", "VENDAS_DB_USER");
        copiar(props, "jakarta.persistence.jdbc.password", "vendas.db.password", "VENDAS_DB_PASSWORD");
        return props;
    }

    private void copiar(Map<String, Object> props, String chaveJpa, String propriedade, String variavel) {
        String valor = System.getProperty(propriedade);
        if (valor == null || valor.isBlank()) {
            valor = System.getenv(variavel);
        }
        if (valor != null && !valor.isBlank()) {
            props.put(chaveJpa, valor);
        }
    }
}
