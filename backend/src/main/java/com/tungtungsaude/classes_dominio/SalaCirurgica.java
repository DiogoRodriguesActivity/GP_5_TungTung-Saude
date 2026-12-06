package main.java.com.tungtungsaude.classes_dominio;

import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "salas_cirurgicas")
public class SalaCirurgica {

    @Id
    private String idSala;

    @Column(nullable = false, unique = true)
    private String nome;

    private String descricao;

    protected SalaCirurgica() {
        this.idSala = UUID.randomUUID().toString();
    }

    public SalaCirurgica(String nome) {
        this();
        this.nome = nome;
    }

    public SalaCirurgica(String nome, String descricao) {
        this(nome);
        this.descricao = descricao;
    }

    public String getIdSala() {
        return idSala;
    }

    public void setIdSala(String idSala) {
        this.idSala = idSala;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SalaCirurgica)) return false;
        SalaCirurgica outra = (SalaCirurgica) o;
        return Objects.equals(idSala, outra.idSala);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSala);
    }
}
