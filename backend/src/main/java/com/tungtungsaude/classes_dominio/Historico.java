package main.java.com.tungtungsaude.classes_dominio;

import java.util.ArrayList;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;

@Entity
@Table(name = "historicos")
public class Historico {
    @Id
    private String idHistorico;
    private String observacoes;
    private String observacoesMedicas;
    @Transient
    private ArrayList<Internacao> internacoes;
    @Transient
    private ArrayList<Consulta> consultas;   
    
    public Historico(){
        this.idHistorico = UUID.randomUUID().toString();
        this.internacoes = new  ArrayList<Internacao>();
        this.consultas = new ArrayList<Consulta>();
    }
    public Historico(String observacoes, String observacoesMedicas){
        this.observacoes = observacoes;
        this.observacoesMedicas = observacoesMedicas;
        this.internacoes = new ArrayList<Internacao>();
        this.consultas = new ArrayList<Consulta>();
    }
    public void adicionarObservacoes(String observacoes){
        this.observacoes = observacoes;
    }
    public void adicionarObservacoesMedicas(String observacoesMedicas){
        this.observacoesMedicas = observacoesMedicas;
    }
    public void adicionarInternacao(Internacao internacao){
        internacoes.add(internacao);
        System.out.println("Internação adicionada com sucesso");
    }
    public void adicionarConsulta(Consulta consulta){
        consultas.add(consulta);
        System.out.println("Consulta adicionada com sucesso");
    }
    public void exibirHistorico(){

        System.out.println("HISTORICO HOSPITALAR \n"+
        "ID HISTORICO: "+ idHistorico + "\n CONSULTAS: "+
        consultas + "\n INTERNAÇÕES: "+ internacoes +
        "OBSERVAÇÕES: "+ observacoes + "OBSERVACOES MÉDICAS: "+
        observacoesMedicas
        );

    }

    public String getIdHistorico() {
        return idHistorico;
    }

    public void setIdHistorico(String idHistorico) {
        this.idHistorico = idHistorico;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public String getObservacoesMedicas() {
        return observacoesMedicas;
    }

    public void setObservacoesMedicas(String observacoesMedicas) {
        this.observacoesMedicas = observacoesMedicas;
    }

    public ArrayList<Internacao> getInternacoes() {
        return internacoes;
    }

    public void setInternacoes(ArrayList<Internacao> internacoes) {
        this.internacoes = internacoes;
    }

    public ArrayList<Consulta> getConsultas() {
        return consultas;
    }

    public void setConsultas(ArrayList<Consulta> consultas) {
        this.consultas = consultas;
    }

}