package main.java.com.tungtungsaude.classes_dominio.subClasses;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import main.java.com.tungtungsaude.classes_dominio.Enum.Especialidade;
import main.java.com.tungtungsaude.classes_dominio.superClasses.ProfissionalSaude;

@Entity
@DiscriminatorValue("ESPECIALISTA")
public class MedicoEspecialista extends ProfissionalSaude {

    public MedicoEspecialista(String registroProfissional, String nome, String telefone, String email) {
        super(registroProfissional, nome, telefone, email);
    }

    public MedicoEspecialista(String registroProfissional, String nome, String telefone, String email, Especialidade especialidade) {
        super(registroProfissional, nome, telefone, email);
        if (especialidade != null) {
            adicionarEspecialidade(especialidade);
        }
    }

    public boolean possuiEspecialidade(Especialidade especialidade) {
        return getEspecialidades().contains(especialidade);
    }

    public Especialidade getEspecialidadePrincipal() {
        if (getEspecialidades().isEmpty()) {
            return null;
        }
        return getEspecialidades().get(0);
    }
}
