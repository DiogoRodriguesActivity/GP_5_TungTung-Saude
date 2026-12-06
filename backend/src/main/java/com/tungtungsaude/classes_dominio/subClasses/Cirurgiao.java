package main.java.com.tungtungsaude.classes_dominio.subClasses;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;

import java.util.ArrayList;
import java.util.List;

import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIncompativelException;
import main.java.com.tungtungsaude.classes_dominio.superClasses.ProfissionalSaude;

@Entity
@DiscriminatorValue("CIRURGIAO")
public class Cirurgiao extends ProfissionalSaude {

    @Transient
    private List<ProcedimentoCirurgico> procedimentosRealizados;

    public Cirurgiao(String registroProfissional, String nome, String telefone, String email) {
        super(registroProfissional, nome, telefone, email);
        this.procedimentosRealizados = new ArrayList<>();
    }

    public void registrarProcedimento(ProcedimentoCirurgico procedimento) {
        if (procedimento == null) {
            throw new IllegalArgumentException("Procedimento não pode ser nulo");
        }
        if (procedimento.getProfissional() != this) {
            throw new ProfissionalIncompativelException("Procedimento não está atribuído a este cirurgião");
        }
        procedimentosRealizados.add(procedimento);
    }

    public List<ProcedimentoCirurgico> getProcedimentosRealizados() {
        return new ArrayList<>(procedimentosRealizados);
    }

    public int getQuantidadeProcedimentos() {
        return procedimentosRealizados.size();
    }
}
