package br.edu.vendas.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;

/**
 * Categoria em árvore (tb_categoria), com auto-relacionamento.
 *
 * categoria_id aponta para a categoria pai; é nulo nas categorias raiz.
 * Ciclos (A dentro de B dentro de A) são bloqueados no CategoriaService
 * e também por uma trigger no banco (sql/01_ddl.sql).
 */
@Entity
@Table(name = "tb_categoria")
@Getter
@Setter
public class Categoria implements EntidadeBase {

    private static final long serialVersionUID = 1L;

    /** Separador usado para exibir o caminho hierárquico: "Eletrônicos > Informática > Notebooks". */
    public static final String SEPARADOR = " > ";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome da categoria.")
    @Size(max = 100, message = "O nome da categoria deve ter no máximo 100 caracteres.")
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoriaPai; // Nulo para categorias raiz

    @OneToMany(mappedBy = "categoriaPai", cascade = CascadeType.ALL)
    private List<Categoria> subcategorias = new ArrayList<>();

    /*
     * Caminho e nível são calculados pelo CategoriaService enquanto o EntityManager
     * está aberto e guardados aqui. Assim a tela não precisa navegar pelos pais
     * (LAZY) depois que a requisição terminou.
     */
    @Transient
    private String caminho;

    @Transient
    private int nivel;

    /** Caminho da categoria pai (vazio nas raízes); também preenchido pelo service. */
    @Transient
    private String caminhoPai;

    public void setNome(String nome) {
        this.nome = nome == null ? null : nome.trim();
    }

    public boolean isRaiz() {
        return categoriaPai == null;
    }

    /**
     * Caminho completo da raiz até esta categoria.
     * Usa o valor já calculado pelo service; se não houver, monta subindo pelos pais
     * (só funciona com o EntityManager aberto).
     */
    public String getCaminho() {
        if (caminho != null) {
            return caminho;
        }
        return montarCaminho();
    }

    /** Monta o caminho subindo pelos pais (com proteção contra ciclos). */
    public String montarCaminho() {
        StringBuilder sb = new StringBuilder(nome == null ? "" : nome);
        Categoria atual = categoriaPai;
        int limite = 0;
        while (atual != null && limite++ < 100) {
            sb.insert(0, atual.getNome() + SEPARADOR);
            atual = atual.getCategoriaPai();
        }
        return sb.toString();
    }

    /** Profundidade na árvore: 0 para raiz, 1 para subcategoria direta, etc. */
    public int calcularNivel() {
        int n = 0;
        Categoria atual = categoriaPai;
        while (atual != null && n < 100) {
            n++;
            atual = atual.getCategoriaPai();
        }
        return n;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Categoria outra)) {
            return false;
        }
        return id != null && id.equals(outra.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Categoria[id=" + id + ", nome=" + nome + "]";
    }
}
