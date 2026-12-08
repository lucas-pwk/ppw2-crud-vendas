package br.edu.vendas.controller;

import br.edu.vendas.model.EntidadeBase;
import br.edu.vendas.service.GenericService;
import br.edu.vendas.util.JSFUtil;
import br.edu.vendas.util.exception.ErroSistemaException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.postgresql.util.PSQLException;

/**
 * Controle genérico de CRUD (evolução do GenericCrud do projeto base).
 *
 * A página alterna entre a listagem e o formulário pelo {@link EstadoCrud}.
 * As subclasses são beans CDI {@code @Named @SessionScoped}; por isso cada página
 * chama {@link #iniciar()} num f:viewAction para sempre abrir na listagem atualizada.
 */
public abstract class GenericCrud<E extends EntidadeBase, S extends GenericService<E>> extends JSFUtil {

    private static final long serialVersionUID = 1L;
    private static final System.Logger LOG = System.getLogger(GenericCrud.class.getName());

    public enum EstadoCrud {
        CRIAR,
        ATUALIZAR,
        LISTAR
    }

    private E entidade;
    private List<E> entidades = new ArrayList<>();
    private List<E> entidadesFiltradas;
    private EstadoCrud estadoCrud = EstadoCrud.LISTAR;

    /** Chamado ao abrir a página (requisição GET): volta para a listagem e recarrega os dados. */
    public void iniciar() {
        descartarEdicao();
        voltarParaLista();
    }

    public void novo() {
        descartarEdicao();
        entidade = novaEntidade();
        estadoCrud = EstadoCrud.CRIAR;
        prepararFormulario();
    }

    public void editar(E item) {
        descartarEdicao();
        E atual = getService().buscarPorId(item.getId());
        if (atual == null) {
            addAviso("Registro não encontrado", "Ele pode ter sido excluído. A lista foi atualizada.");
            carregarLista();
            return;
        }
        entidade = atual;
        estadoCrud = EstadoCrud.ATUALIZAR;
        prepararFormulario();
    }

    public void salvar() {
        boolean inclusao = entidade.getId() == null;
        try {
            getService().salvar(entidade);
            aposSalvar();
            addInfo("Sucesso", inclusao ? "Registro cadastrado com sucesso." : "Registro atualizado com sucesso.");
            voltarParaLista();
        } catch (ErroSistemaException ex) {
            addErro("Atenção", ex.getMessage());
        } catch (Exception ex) {
            LOG.log(System.Logger.Level.ERROR, "Erro ao salvar", ex);
            addErro("Não foi possível salvar", traduzirErro(ex));
        }
    }

    public void excluir(E item) {
        try {
            String mensagem = getService().excluir(item);
            aposExcluir(item);
            addInfo("Sucesso", mensagem);
        } catch (ErroSistemaException ex) {
            addErro("Não foi possível excluir", ex.getMessage());
        } catch (Exception ex) {
            LOG.log(System.Logger.Level.ERROR, "Erro ao excluir", ex);
            addErro("Não foi possível excluir", traduzirErro(ex));
        }
        carregarLista();
    }

    /** Botão "Atualizar lista" / "Voltar" da barra (mesmo comportamento do projeto base). */
    public void listar() {
        if (estadoCrud != EstadoCrud.LISTAR) {
            cancelar();
            return;
        }
        carregarLista();
        if (entidades == null || entidades.isEmpty()) {
            addAviso("Nenhum item encontrado.");
        }
    }

    public void cancelar() {
        descartarEdicao();
        voltarParaLista();
    }

    protected void voltarParaLista() {
        estadoCrud = EstadoCrud.LISTAR;
        entidade = null;
        carregarLista();
    }

    /** Recarrega a listagem; se o banco falhar, mostra uma mensagem em vez da página de erro. */
    protected void carregarLista() {
        try {
            recarregarDados();
        } catch (RuntimeException ex) {
            LOG.log(System.Logger.Level.ERROR, "Erro ao carregar a listagem", ex);
            entidades = new ArrayList<>();
            entidadesFiltradas = null;
            addErro("Banco de dados", "Não foi possível carregar os dados. Verifique se o PostgreSQL está rodando "
                    + "e se os scripts da pasta /sql foram executados.");
        }
    }

    /** Busca os dados da listagem. As subclasses podem complementar (chamando super). */
    protected void recarregarDados() {
        entidades = getService().listar();
        entidadesFiltradas = null;
    }

    // ---- Ganchos opcionais para as subclasses ----

    /** Carrega o que o formulário precisa (listas de seleção etc.). */
    protected void prepararFormulario() {
    }

    /** Executado depois que o service gravou com sucesso. */
    protected void aposSalvar() {
    }

    /** Executado depois de uma exclusão bem-sucedida. */
    protected void aposExcluir(E item) {
    }

    /** Executado quando uma edição é abandonada sem salvar. */
    protected void descartarEdicao() {
    }

    /**
     * Converte exceções técnicas (Bean Validation, restrições do PostgreSQL)
     * em mensagens que o usuário entende.
     */
    protected String traduzirErro(Throwable ex) {
        Throwable causa = ex;
        while (causa != null) {
            if (causa instanceof ConstraintViolationException cve) {
                return cve.getConstraintViolations().stream()
                        .map(ConstraintViolation::getMessage)
                        .distinct()
                        .collect(Collectors.joining(" "));
            }
            if (causa instanceof SQLException sql && sql.getSQLState() != null) {
                switch (sql.getSQLState()) {
                    case "23505":
                        return "Já existe um registro com esses dados (valor duplicado).";
                    case "23503":
                        return "O registro está ligado a outros cadastros e não pode ser removido ou alterado.";
                    case "23514":
                        return "Os dados informados não respeitam as regras do banco de dados.";
                    case "P0001":
                        // Erro levantado por trigger (ex.: ciclo na árvore de categorias)
                        if (sql instanceof PSQLException psql && psql.getServerErrorMessage() != null) {
                            return psql.getServerErrorMessage().getMessage();
                        }
                        return sql.getMessage();
                    default:
                        break;
                }
            }
            causa = causa.getCause();
        }
        return "Ocorreu um erro inesperado. Tente novamente ou contate o suporte.";
    }

    // ---- Getters e setters usados pelas páginas ----

    public E getEntidade() {
        return entidade;
    }

    public List<E> getEntidades() {
        return entidades;
    }

    public List<E> getEntidadesFiltradas() {
        return entidadesFiltradas;
    }

    public void setEntidadesFiltradas(List<E> entidadesFiltradas) {
        this.entidadesFiltradas = entidadesFiltradas;
    }

    public EstadoCrud getEstadoCrud() {
        return estadoCrud;
    }

    public boolean isListando() {
        return estadoCrud == EstadoCrud.LISTAR;
    }

    public abstract E novaEntidade();

    public abstract S getService();
}
