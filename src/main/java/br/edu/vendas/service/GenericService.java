package br.edu.vendas.service;

import br.edu.vendas.model.EntidadeBase;
import br.edu.vendas.util.exception.ErroSistemaException;
import java.io.Serializable;
import java.util.List;

/**
 * Operações de negócio comuns a todos os cadastros
 * (equivale ao GenericLogic do projeto base).
 */
public interface GenericService<E extends EntidadeBase> extends Serializable {

    E salvar(E entidade) throws ErroSistemaException;

    /**
     * Exclui a entidade e devolve a mensagem de sucesso que será exibida ao usuário.
     */
    String excluir(E entidade) throws ErroSistemaException;

    List<E> listar();

    E buscarPorId(Long id);
}
