package br.edu.vendas.service;

import br.edu.vendas.dao.MarcaDAO;
import br.edu.vendas.model.Marca;
import br.edu.vendas.util.Transacional;
import br.edu.vendas.util.exception.ErroSistemaException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;

/**
 * Regras de negócio de Marca:
 * - o nome é obrigatório e não pode se repetir (sem diferenciar maiúsculas);
 * - marca com produtos não é apagada: é inativada (exclusão lógica);
 * - marca sem produtos é apagada do banco (exclusão física).
 */
@ApplicationScoped
public class MarcaService implements GenericService<Marca> {

    private static final long serialVersionUID = 1L;

    @Inject
    private MarcaDAO dao;

    @Override
    @Transacional
    public Marca salvar(Marca marca) throws ErroSistemaException {
        if (marca.getNome() == null || marca.getNome().isBlank()) {
            throw new ErroSistemaException("Informe o nome da marca.");
        }
        if (dao.existeNome(marca.getNome(), marca.getId())) {
            throw new ErroSistemaException("Já existe uma marca chamada \"" + marca.getNome() + "\".");
        }
        if (marca.getAtivo() == null) {
            marca.setAtivo(Boolean.TRUE);
        }
        return dao.salvar(marca);
    }

    @Override
    @Transacional
    public String excluir(Marca marca) throws ErroSistemaException {
        Marca gerenciada = dao.buscarPorId(marca.getId());
        if (gerenciada == null) {
            throw new ErroSistemaException("A marca não existe mais. Atualize a lista.");
        }
        long produtos = dao.contarProdutos(gerenciada.getId());
        if (produtos > 0) {
            if (!gerenciada.isAtiva()) {
                throw new ErroSistemaException("A marca \"" + gerenciada.getNome() + "\" já está inativa e ainda possui "
                        + produtos + " produto(s). Exclua ou troque a marca desses produtos para removê-la.");
            }
            gerenciada.setAtivo(Boolean.FALSE);
            return "A marca \"" + gerenciada.getNome() + "\" possui " + produtos
                    + " produto(s) e por isso foi inativada (exclusão lógica).";
        }
        dao.remover(gerenciada);
        return "A marca \"" + gerenciada.getNome() + "\" foi excluída.";
    }

    @Override
    public List<Marca> listar() {
        return dao.listar();
    }

    public List<Marca> listarAtivas() {
        return dao.listarAtivas();
    }

    @Override
    public Marca buscarPorId(Long id) {
        return dao.buscarPorId(id);
    }

    public long contarAtivas() {
        return dao.contarAtivas();
    }
}
