package br.edu.vendas.service;

import br.edu.vendas.dao.CategoriaDAO;
import br.edu.vendas.model.Categoria;
import br.edu.vendas.model.CategoriaOpcao;
import br.edu.vendas.util.Transacional;
import br.edu.vendas.util.exception.ErroSistemaException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Regras de negócio da árvore de categorias:
 * - subcategorias em quantos níveis forem necessários;
 * - nenhuma categoria pode ficar dentro dela mesma ou de uma descendente (ciclo);
 * - não pode haver duas categorias com o mesmo nome debaixo do mesmo pai;
 * - categoria com subcategorias ou produtos não pode ser excluída.
 */
@ApplicationScoped
public class CategoriaService implements GenericService<Categoria> {

    private static final long serialVersionUID = 1L;
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    @Inject
    private CategoriaDAO dao;

    @Override
    @Transacional
    public Categoria salvar(Categoria categoria) throws ErroSistemaException {
        if (categoria.getNome() == null || categoria.getNome().isBlank()) {
            throw new ErroSistemaException("Informe o nome da categoria.");
        }

        Categoria pai = null;
        if (categoria.getCategoriaPai() != null) {
            pai = dao.buscarPorId(categoria.getCategoriaPai().getId());
            if (pai == null) {
                throw new ErroSistemaException("A categoria pai selecionada não existe mais. Atualize a página.");
            }
            if (categoria.getId() != null) {
                verificarCiclo(categoria, pai);
            }
        }

        Long paiId = pai == null ? null : pai.getId();
        if (dao.existeNomeNoMesmoPai(categoria.getNome(), paiId, categoria.getId())) {
            throw new ErroSistemaException(pai == null
                    ? "Já existe uma categoria raiz chamada \"" + categoria.getNome() + "\"."
                    : "Já existe uma subcategoria \"" + categoria.getNome() + "\" dentro de \"" + pai.getNome() + "\".");
        }

        categoria.setCategoriaPai(pai);
        return dao.salvar(categoria);
    }

    /**
     * Sobe pela árvore a partir do novo pai. Se encontrar a própria categoria,
     * o novo pai é ela mesma ou uma descendente dela: isso formaria um ciclo.
     */
    private void verificarCiclo(Categoria categoria, Categoria novoPai) throws ErroSistemaException {
        Set<Long> visitados = new HashSet<>();
        Categoria atual = novoPai;
        while (atual != null && visitados.add(atual.getId())) {
            if (categoria.getId().equals(atual.getId())) {
                throw new ErroSistemaException(novoPai.getId().equals(categoria.getId())
                        ? "Uma categoria não pode ser subcategoria dela mesma."
                        : "A categoria \"" + categoria.getNome() + "\" não pode ficar dentro de \""
                        + novoPai.getNome() + "\", que é uma de suas subcategorias (isso formaria um ciclo).");
            }
            atual = atual.getCategoriaPai();
        }
    }

    @Override
    @Transacional
    public String excluir(Categoria categoria) throws ErroSistemaException {
        Categoria gerenciada = dao.buscarPorId(categoria.getId());
        if (gerenciada == null) {
            throw new ErroSistemaException("A categoria não existe mais. Atualize a lista.");
        }
        long subcategorias = dao.contarSubcategorias(gerenciada.getId());
        if (subcategorias > 0) {
            throw new ErroSistemaException("A categoria \"" + gerenciada.getNome() + "\" possui " + subcategorias
                    + " subcategoria(s). Exclua ou mova as subcategorias antes de excluí-la.");
        }
        long produtos = dao.contarProdutos(gerenciada.getId());
        if (produtos > 0) {
            throw new ErroSistemaException("A categoria \"" + gerenciada.getNome() + "\" está ligada a " + produtos
                    + " produto(s). Troque a categoria desses produtos antes de excluí-la.");
        }
        dao.remover(gerenciada);
        return "A categoria \"" + gerenciada.getNome() + "\" foi excluída.";
    }

    /**
     * Todas as categorias na ordem da árvore (cada pai seguido das suas subcategorias,
     * em ordem alfabética), com caminho e nível já preenchidos.
     */
    @Override
    public List<Categoria> listar() {
        return ordenarEmArvore(dao.listarTodas());
    }

    @Override
    public Categoria buscarPorId(Long id) {
        return dao.buscarPorId(id);
    }

    public long contar() {
        return dao.contar();
    }

    /**
     * Opções para o p:selectOneMenu hierárquico.
     *
     * @param emOrdem    lista devolvida por {@link #listar()}
     * @param idExcluido categoria em edição: ela e suas descendentes ficam fora da lista,
     *                   pois não podem ser escolhidas como pai (null para não excluir nada)
     */
    public List<CategoriaOpcao> montarOpcoes(List<Categoria> emOrdem, Long idExcluido) {
        Set<Long> bloqueados = new HashSet<>();
        if (idExcluido != null) {
            bloqueados.add(idExcluido);
            // Como a lista está em ordem de árvore, o pai sempre aparece antes dos filhos
            for (Categoria c : emOrdem) {
                Long paiId = idDoPai(c);
                if (paiId != null && bloqueados.contains(paiId)) {
                    bloqueados.add(c.getId());
                }
            }
        }
        List<CategoriaOpcao> opcoes = new ArrayList<>();
        for (Categoria c : emOrdem) {
            if (!bloqueados.contains(c.getId())) {
                opcoes.add(new CategoriaOpcao(c, c.getNivel()));
            }
        }
        return opcoes;
    }

    /**
     * Ordena em profundidade (pré-ordem) e preenche caminho, caminhoPai e nível.
     * Usa apenas o id do pai, então não depende de carregamento LAZY.
     */
    public List<Categoria> ordenarEmArvore(List<Categoria> todas) {
        Map<Long, Categoria> porId = new HashMap<>();
        for (Categoria c : todas) {
            porId.put(c.getId(), c);
        }

        Map<Long, List<Categoria>> filhosPorPai = new HashMap<>();
        List<Categoria> raizes = new ArrayList<>();
        for (Categoria c : todas) {
            Long paiId = idDoPai(c);
            if (paiId == null || !porId.containsKey(paiId)) {
                raizes.add(c);
            } else {
                filhosPorPai.computeIfAbsent(paiId, k -> new ArrayList<>()).add(c);
            }
        }

        Collator collator = Collator.getInstance(PT_BR);
        collator.setStrength(Collator.SECONDARY);
        Comparator<Categoria> porNome = Comparator.comparing(Categoria::getNome, collator);
        raizes.sort(porNome);
        filhosPorPai.values().forEach(lista -> lista.sort(porNome));

        Set<Long> visitados = new LinkedHashSet<>();
        List<Categoria> resultado = new ArrayList<>();
        for (Categoria raiz : raizes) {
            adicionar(raiz, null, 0, filhosPorPai, visitados, resultado);
        }
        // Segurança: se houvesse um ciclo gravado no banco, essas categorias não seriam alcançadas
        for (Categoria c : todas) {
            if (!visitados.contains(c.getId())) {
                adicionar(c, null, 0, filhosPorPai, visitados, resultado);
            }
        }
        return resultado;
    }

    private void adicionar(Categoria categoria, String caminhoPai, int nivel,
            Map<Long, List<Categoria>> filhosPorPai, Set<Long> visitados, List<Categoria> resultado) {
        if (!visitados.add(categoria.getId())) {
            return;
        }
        categoria.setCaminhoPai(caminhoPai);
        categoria.setCaminho(caminhoPai == null ? categoria.getNome() : caminhoPai + Categoria.SEPARADOR + categoria.getNome());
        categoria.setNivel(nivel);
        resultado.add(categoria);
        for (Categoria filho : filhosPorPai.getOrDefault(categoria.getId(), List.of())) {
            adicionar(filho, categoria.getCaminho(), nivel + 1, filhosPorPai, visitados, resultado);
        }
    }

    private Long idDoPai(Categoria c) {
        return c.getCategoriaPai() == null ? null : c.getCategoriaPai().getId();
    }
}
