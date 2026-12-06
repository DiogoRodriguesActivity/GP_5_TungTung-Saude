package main.java.com.tungtungsaude.classes_dominio.superClasses;

import java.util.ArrayList;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import main.java.com.tungtungsaude.classes_dominio.Paciente;
import main.java.com.tungtungsaude.classes_dominio.Enum.Especialidade;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIndisponivelException;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalInelegivelException;
@Entity
@Table(name = "profissionais")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_profissional", discriminatorType = DiscriminatorType.STRING)
public abstract class ProfissionalSaude {
    @Id
    private String registroProfissional;
    private String nome;
    private String telefone;
    private String email;
    @ElementCollection
    @CollectionTable(name = "profissional_especialidades", joinColumns = @JoinColumn(name = "profissional_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "especialidade")
    private ArrayList<Especialidade> atuacoes;
    private Boolean disponibilidade;


    protected ProfissionalSaude() {
        atuacoes = new ArrayList<Especialidade>();
        disponibilidade = true;
    }

    public ProfissionalSaude(String registroProfissional,String nome, String telefone, String email){
        this.registroProfissional = registroProfissional;
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        atuacoes = new ArrayList<Especialidade>();
        disponibilidade = true;

    }
    public void adicionarAtuacao(Especialidade atuacao){
        atuacoes.add(atuacao);
    }
    public void removerAtuacao(Especialidade atuacao){
        atuacoes.remove(atuacao);
    }
    public ArrayList<Especialidade> getEspecialidades(){
        return atuacoes;
    }
    public void internarPaciente(Consulta consulta, Paciente paciente) throws ProfissionalInelegivelException{
        
        if(this == consulta.getProfissional()){
            if(paciente == consulta.getPaciente()){

            }
            else{
                throw new ProfissionalInelegivelException("Esse profissional não consulta esse paciente");
            }
        }
        else{
            throw new ProfissionalIndisponivelException("Esse profissional não está assignado a esta consulta");
        }
    }
    public void adicionarObservacao(Consulta consulta, String observacao) throws ProfissionalIndisponivelException{
        if(this == consulta.getProfissional()){
            consulta.adicionarObservacoes(observacao);
        }
        else{
            throw new ProfissionalIndisponivelException("Esse profissional não está assignado a esta consulta");
        }
    }
    public boolean VerificarDisponibilidade(){
        if(disponibilidade){
            return true;
        }
        else{
            return false;
        }
    }



    public String getRegistroProfissional() {
        return registroProfissional;
    }



    public void setRegistroProfissional(String registroProfissional) {
        this.registroProfissional = registroProfissional;
    }



    public String getNome() {
        return nome;
    }



    public void setNome(String nome) {
        this.nome = nome;
    }



    public String getTelefone() {
        return telefone;
    }



    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }



    public String getEmail() {
        return email;
    }



    public void setEmail(String email) {
        this.email = email;
    }



    public ArrayList<Especialidade> getAtuacao() {
        return atuacoes;
    }



    public void adicionarEspecialidade(Especialidade especialidade){
        atuacoes.add(especialidade);
    }
    public void removerEspecialidade(Especialidade especialidade){
        atuacoes.remove(especialidade);
    }


    public Boolean getDisponibilidade() {
        return disponibilidade;
    }



    public void setDisponibilidade(Boolean disponibilidade) {
        this.disponibilidade = disponibilidade;
    }
    

}
