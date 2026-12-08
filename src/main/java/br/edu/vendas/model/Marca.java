package br.edu.vendas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;

/**
 * Marca dos produtos (tb_marca). O nome é único, sem diferenciar maiúsculas/minúsculas
 * (regra garantida no MarcaService e por índice único no banco).
 */
@Entity
@Table(name = "tb_marca", uniqueConstraints = @UniqueConstraint(name = "uk_marca_nome", columnNames = "nome"))
@Getter
@Setter
public class Marca implements EntidadeBase {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome da marca.")
    @Size(max = 100, message = "O nome da marca deve ter no máximo 100 caracteres.")
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
    @Column(name = "descricao", length = 255)
    private String descricao;

    @NotNull
    @Column(name = "ativo", nullable = false)
    private Boolean ativo = Boolean.TRUE;

    public void setNome(String nome) {
        this.nome = nome == null ? null : nome.trim();
    }

    public void setDescricao(String descricao) {
        this.descricao = (descricao == null || descricao.isBlank()) ? null : descricao.trim();
    }

    public boolean isAtiva() {
        return Boolean.TRUE.equals(ativo);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Marca outra)) {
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
        return "Marca[id=" + id + ", nome=" + nome + "]";
    }
}
