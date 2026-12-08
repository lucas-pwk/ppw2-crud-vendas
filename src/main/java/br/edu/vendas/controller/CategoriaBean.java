package br.edu.vendas.controller;

import br.edu.vendas.model.Categoria;
import br.edu.vendas.model.CategoriaOpcao;
import br.edu.vendas.service.CategoriaService;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;

@Named
@SessionScoped
public class CategoriaBean extends GenericCrud<Categoria, CategoriaService> {

    private static final long serialVersionUID = 1L;

    @Inject
    private CategoriaService service;

    /** Opções do menu "Categoria pai" (sem a própria categoria e suas descendentes). */
    private List<CategoriaOpcao> opcoesCategoriaPai = new ArrayList<>();

    /** Árvore exibida no diálogo "Ver árvore". */
    private TreeNode<String> arvore = new DefaultTreeNode<>("Categorias", null);

    /** Quantidade de subcategorias diretas de cada categoria (id -> quantidade). */
    private final Map<Long, Integer> quantidadeFilhos = new HashMap<>();

    @Override
    public Categoria novaEntidade() {
        return new Categoria();
    }

    @Override
    public CategoriaService getService() {
        return service;
    }

    @Override
    protected void recarregarDados() {
        super.recarregarDados();
        montarArvore(getEntidades());
    }

    @Override
    protected void prepararFormulario() {
        opcoesCategoriaPai = service.montarOpcoes(service.listar(), getEntidade().getId());
    }

    /** Botão "+" da tabela: abre o formulário já com a categoria pai escolhida. */
    public void novaSubcategoria(Categoria pai) {
        novo();
        getEntidade().setCategoriaPai(pai);
    }

    /** Prévia do caminho que a categoria terá depois de salva. */
    public String getCaminhoPrevisto() {
        Categoria categoria = getEntidade();
        if (categoria == null) {
            return "";
        }
        String nome = (categoria.getNome() == null || categoria.getNome().isBlank())
                ? "(nova categoria)" : categoria.getNome();
        if (categoria.getCategoriaPai() == null) {
            return nome;
        }
        Long paiId = categoria.getCategoriaPai().getId();
        for (CategoriaOpcao opcao : opcoesCategoriaPai) {
            if (opcao.getCategoria().getId().equals(paiId)) {
                return opcao.getCategoria().getCaminho() + Categoria.SEPARADOR + nome;
            }
        }
        return nome;
    }

    public int quantidadeSubcategorias(Categoria categoria) {
        return quantidadeFilhos.getOrDefault(categoria.getId(), 0);
    }

    private void montarArvore(List<Categoria> emOrdem) {
        arvore = new DefaultTreeNode<>("Categorias", null);
        quantidadeFilhos.clear();
        Map<Long, TreeNode<String>> nos = new HashMap<>();
        for (Categoria c : emOrdem) {
            Long paiId = c.getCategoriaPai() == null ? null : c.getCategoriaPai().getId();
            TreeNode<String> noPai = paiId == null ? arvore : nos.getOrDefault(paiId, arvore);
            TreeNode<String> no = new DefaultTreeNode<>(c.getNome(), noPai);
            no.setExpanded(true);
            nos.put(c.getId(), no);
            if (paiId != null) {
                quantidadeFilhos.merge(paiId, 1, Integer::sum);
            }
        }
    }

    public List<CategoriaOpcao> getOpcoesCategoriaPai() {
        return opcoesCategoriaPai;
    }

    public TreeNode<String> getArvore() {
        return arvore;
    }
}
