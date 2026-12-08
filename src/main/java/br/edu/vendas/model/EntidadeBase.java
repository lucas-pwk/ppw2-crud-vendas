package br.edu.vendas.model;

import java.io.Serializable;

/**
 * Contrato comum das entidades: todas têm um id numérico.
 * Permite que o CRUD genérico, os DAOs e os conversores trabalhem com qualquer entidade.
 */
public interface EntidadeBase extends Serializable {

    Long getId();
}
