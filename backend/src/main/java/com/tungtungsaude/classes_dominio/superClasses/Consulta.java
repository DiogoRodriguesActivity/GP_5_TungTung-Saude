package main.java.com.tungtungsaude.classes_dominio.superClasses;
import main.java.com.tungtungsaude.classes_dominio.Enum.SituacaoConsulta;
import main.java.com.tungtungsaude.classes_dominio.Enum.Especialidade;
import main.java.com.tungtungsaude.classes_dominio.Paciente;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIndisponivelException;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalInelegivelException;
import java.time.LocalDateTime;
public abstract class Consulta{
    private LocalDateTime dataConsulta;
    private SituacaoConsulta status;
    private String motivo;
    private String observacoes;
    private ProfissionalSaude profissional;
    private Paciente paciente;
    private Especialidade especialidade;

    public Consulta(LocalDateTime dataConsulta,String motivo,ProfissionalSaude profissional,Paciente paciente,Especialidade especialidade){
        this.dataConsulta = dataConsulta;
        this.motivo = motivo;
        this.profissional = profissional;
        this.paciente = paciente;
        this.especialidade = especialidade;
        status = SituacaoConsulta.AGENDADA;
    }

    private void validarTransicao(SituacaoConsulta novo) {
        if (novo == null) {
            throw new IllegalArgumentException("Nova situação não pode ser nula");
        }
        if (status == null) {
            return;
        }
        if (status == novo) {
            return;
        }
        boolean permitido;
        switch (status) {
            case AGENDADA:
                permitido = novo == SituacaoConsulta.CONFIRMADA
                        || novo == SituacaoConsulta.EM_ATENDIMENTO
                        || novo == SituacaoConsulta.CANCELADA
                        || novo == SituacaoConsulta.NAO_COMPARECEU;
                break;
            case CONFIRMADA:
                permitido = novo == SituacaoConsulta.EM_ATENDIMENTO
                        || novo == SituacaoConsulta.CANCELADA
                        || novo == SituacaoConsulta.NAO_COMPARECEU;
                break;
            case EM_ATENDIMENTO:
                permitido = novo == SituacaoConsulta.CONCLUIDA
                        || novo == SituacaoConsulta.CANCELADA;
                break;
            case CONCLUIDA:
            case CANCELADA:
            case NAO_COMPARECEU:
            default:
                permitido = false;
                break;
        }
        if (!permitido) {
            throw new IllegalStateException("Transição inválida de " + status + " para " + novo);
        }
    }

    public boolean isFinalizada() {
        return status == SituacaoConsulta.CONCLUIDA
                || status == SituacaoConsulta.CANCELADA
                || status == SituacaoConsulta.NAO_COMPARECEU;
    }

    public Especialidade getEspecialidade() {
        return especialidade;
    }
    public void setEspecialidade(Especialidade especialidade) {
        this.especialidade = especialidade;
    }
    public Paciente getPaciente() {
        return paciente;
    }
    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }
    public void adicionarPaciente(Paciente paciente){
        this.paciente = paciente;
    }
    public void realizarConsulta(){
        validarTransicao(SituacaoConsulta.CONCLUIDA);
        status = SituacaoConsulta.CONCLUIDA;
        System.out.println("Consulta concluida");
    }

    public void adicionarMotivo(String motivo){
        this.motivo = motivo;
    }
    public void adicionarObservacoes(String observacoes){
        this.observacoes = observacoes;
    }

    public abstract void assignarProfissional(ProfissionalSaude profissional) throws ProfissionalInelegivelException, ProfissionalIndisponivelException;

    public void agendarConsulta(LocalDateTime dataConsulta){
        if (isFinalizada()) {
            throw new IllegalStateException("Consulta " + status + " não pode voltar a ser agendada sem um novo agendamento");
        }
        this.dataConsulta = dataConsulta;
        status = SituacaoConsulta.AGENDADA;
    }

    public void confirmar(){
        validarTransicao(SituacaoConsulta.CONFIRMADA);
        status = SituacaoConsulta.CONFIRMADA;
        System.out.println("Consulta confirmada com sucesso");
    }

    public void iniciar(){
        validarTransicao(SituacaoConsulta.EM_ATENDIMENTO);
        status = SituacaoConsulta.EM_ATENDIMENTO;
        System.out.println("Consulta Iniciada");
    }
    public void cancelar(){
        validarTransicao(SituacaoConsulta.CANCELADA);
        status = SituacaoConsulta.CANCELADA;
        System.out.println("Consulta cancelada");
    }
    public void registrarNaoComparecimento(){
        validarTransicao(SituacaoConsulta.NAO_COMPARECEU);
        status = SituacaoConsulta.NAO_COMPARECEU;
        System.out.println("Paciente não compareceu");
    }
    public LocalDateTime getDataConsulta() {
        return dataConsulta;
    }
    public void setDataConsulta(LocalDateTime dataConsulta) {
        this.dataConsulta = dataConsulta;
    }
    public SituacaoConsulta getStatus() {
        return status;
    }
    public void setStatus(SituacaoConsulta status) {
        validarTransicao(status);
        this.status = status;
    }
    public String getMotivo() {
        return motivo;
    }
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
    public String getObservacoes() {
        return observacoes;
    }
    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
    public ProfissionalSaude getProfissional() {
        return profissional;
    }
    public void setProfissional(ProfissionalSaude profissional) {
        this.profissional = profissional;
    }
}
