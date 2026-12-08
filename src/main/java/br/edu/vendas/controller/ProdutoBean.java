package br.edu.vendas.controller;

import br.edu.vendas.model.Categoria;
import br.edu.vendas.model.CategoriaOpcao;
import br.edu.vendas.model.Marca;
import br.edu.vendas.model.Produto;
import br.edu.vendas.service.CategoriaService;
import br.edu.vendas.service.MarcaService;
import br.edu.vendas.service.ProdutoService;
import br.edu.vendas.util.ArmazenamentoImagem;
import br.edu.vendas.util.exception.ErroSistemaException;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

/**
 * Cadastro de produtos com upload de imagem.
 *
 * Fluxo da imagem: o arquivo é validado e gravado assim que o usuário o escolhe
 * (para aparecer a pré-visualização), mas só passa a valer para o produto ao salvar.
 * Se o usuário voltar sem salvar, as imagens enviadas nessa edição são apagadas;
 * se salvar com uma imagem nova, a antiga é apagada.
 */
@Named
@SessionScoped
public class ProdutoBean extends GenericCrud<Produto, ProdutoService> {

    private static final long serialVersionUID = 1L;

    @Inject
    private ProdutoService service;

    @Inject
    private MarcaService marcaService;

    @Inject
    private CategoriaService categoriaService;

    private List<Marca> marcas = new ArrayList<>();
    private List<CategoriaOpcao> opcoesCategoria = new ArrayList<>();

    /** Caminho hierárquico de cada categoria (id -> "Eletrônicos > Informática > Notebooks"). */
    private final Map<Long, String> caminhosCategoria = new HashMap<>();

    /** Imagem que o produto tinha ao abrir o formulário. */
    private String imagemOriginal;

    /** Imagens enviadas nesta edição e ainda não salvas no produto. */
    private final List<String> imagensPendentes = new ArrayList<>();

    @Override
    public Produto novaEntidade() {
        return new Produto();
    }

    @Override
    public ProdutoService getService() {
        return service;
    }

    @Override
    protected void recarregarDados() {
        super.recarregarDados();
        caminhosCategoria.clear();
        for (Categoria c : categoriaService.listar()) {
            caminhosCategoria.put(c.getId(), c.getCaminho());
        }
    }

    @Override
    protected void prepararFormulario() {
        marcas = new ArrayList<>(marcaService.listarAtivas());
        Marca marcaAtual = getEntidade().getMarca();
        if (marcaAtual != null && !marcas.contains(marcaAtual)) {
            // Produto antigo de marca inativa: mantém a opção para não perder o valor
            marcas.add(marcaAtual);
        }
        opcoesCategoria = categoriaService.montarOpcoes(categoriaService.listar(), null);
        imagemOriginal = getEntidade().getCaminhoImagem();
        imagensPendentes.clear();
    }

    // ---------------- Imagem ----------------

    /** Listener do p:fileUpload. */
    public void enviarImagem(FileUploadEvent evento) {
        if (getEntidade() == null) {
            return;
        }
        UploadedFile arquivo = evento.getFile();
        try {
            if (arquivo == null || arquivo.getSize() == 0) {
                throw new ErroSistemaException("Nenhum arquivo foi recebido.");
            }
            if (arquivo.getSize() > ArmazenamentoImagem.TAMANHO_MAXIMO) {
                throw new ErroSistemaException("A imagem deve ter no máximo 2 MB.");
            }
            String nomeGravado = ArmazenamentoImagem.salvar(arquivo.getFileName(), arquivo.getContent());
            descartarSePendente(getEntidade().getCaminhoImagem());
            getEntidade().setCaminhoImagem(nomeGravado);
            imagensPendentes.add(nomeGravado);
            addInfo("Imagem carregada", "Clique em Salvar para gravá-la no produto.");
        } catch (ErroSistemaException ex) {
            addErro("Imagem não aceita", ex.getMessage());
        }
    }

    public void removerImagem() {
        if (getEntidade() == null) {
            return;
        }
        descartarSePendente(getEntidade().getCaminhoImagem());
        getEntidade().setCaminhoImagem(null);
        addAviso("Imagem removida", "Clique em Salvar para confirmar a remoção.");
    }

    private void descartarSePendente(String nome) {
        if (nome != null && imagensPendentes.remove(nome)) {
            ArmazenamentoImagem.excluir(nome);
        }
    }

    @Override
    protected void aposSalvar() {
        String imagemAtual = getEntidade().getCaminhoImagem();
        if (imagemOriginal != null && !imagemOriginal.equals(imagemAtual)) {
            ArmazenamentoImagem.excluir(imagemOriginal);
        }
        imagensPendentes.clear();
        imagemOriginal = null;
    }

    @Override
    protected void descartarEdicao() {
        for (String nome : imagensPendentes) {
            ArmazenamentoImagem.excluir(nome);
        }
        imagensPendentes.clear();
        imagemOriginal = null;
    }

    @Override
    protected void aposExcluir(Produto produto) {
        ArmazenamentoImagem.excluir(produto.getCaminhoImagem());
    }

    // ---------------- Apoio às páginas ----------------

    public String caminhoCategoria(Produto produto) {
        if (produto == null || produto.getCategoria() == null) {
            return "";
        }
        return caminhosCategoria.getOrDefault(produto.getCategoria().getId(), produto.getCategoria().getNome());
    }

    public List<Marca> getMarcas() {
        return marcas;
    }

    public List<CategoriaOpcao> getOpcoesCategoria() {
        return opcoesCategoria;
    }

    public long getTamanhoMaximoImagem() {
        return ArmazenamentoImagem.TAMANHO_MAXIMO;
    }
}
