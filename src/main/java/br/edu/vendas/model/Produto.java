package br.edu.vendas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;

/**
 * Produto do catálogo (tb_produto), sempre ligado a uma marca e a uma categoria.
 *
 * caminhoImagem guarda apenas o nome do arquivo gerado no upload (ex.: "3f2a...c1.png");
 * o arquivo fica numa pasta fora do WAR (ver util.ArmazenamentoImagem).
 */
@Entity
@Table(name = "tb_produto")
@Getter
@Setter
public class Produto implements EntidadeBase {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome do produto.")
    @Size(max = 150, message = "O nome do produto deve ter no máximo 150 caracteres.")
    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Size(max = 5000, message = "A descrição deve ter no máximo 5000 caracteres.")
    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @NotNull(message = "Informe o preço.")
    @Positive(message = "O preço deve ser maior que zero.")
    @Digits(integer = 10, fraction = 2, message = "Preço inválido (até 10 dígitos e 2 casas decimais).")
    @Column(name = "preco", nullable = false, precision = 12, scale = 2)
    private BigDecimal preco;

    @NotNull(message = "Informe a quantidade em estoque.")
    @PositiveOrZero(message = "A quantidade em estoque não pode ser negativa.")
    @Column(name = "quantidade_estoque", nullable = false)
    private Integer quantidadeEstoque = 0;

    @NotNull(message = "Selecione a marca.")
    @ManyToOne(optional = false)
    @JoinColumn(name = "marca_id", nullable = false)
    private Marca marca;

    @NotNull(message = "Selecione a categoria.")
    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Size(max = 255)
    @Column(name = "caminho_imagem", length = 255)
    private String caminhoImagem;

    public void setNome(String nome) {
        this.nome = nome == null ? null : nome.trim();
    }

    public void setDescricao(String descricao) {
        this.descricao = (descricao == null || descricao.isBlank()) ? null : descricao.trim();
    }

    public boolean isPossuiImagem() {
        return caminhoImagem != null && !caminhoImagem.isBlank();
    }

    public boolean isSemEstoque() {
        return quantidadeEstoque == null || quantidadeEstoque <= 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Produto outro)) {
            return false;
        }
        return id != null && id.equals(outro.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Produto[id=" + id + ", nome=" + nome + "]";
    }
}
