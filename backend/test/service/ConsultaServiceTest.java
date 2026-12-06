package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import main.java.com.tungtungsaude.classes_dominio.Enum.Especialidade;
import main.java.com.tungtungsaude.classes_dominio.Enum.SituacaoConsulta;
import main.java.com.tungtungsaude.classes_dominio.Enum.StatusCirurgico;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.AtendimentoIndisponivelException;
import main.java.com.tungtungsaude.classes_dominio.Exceptions.ProfissionalIncompativelException;
import main.java.com.tungtungsaude.classes_dominio.Paciente;
import main.java.com.tungtungsaude.classes_dominio.SalaCirurgica;
import main.java.com.tungtungsaude.classes_dominio.subClasses.Cirurgiao;
import main.java.com.tungtungsaude.classes_dominio.subClasses.ClinicoGeral;
import main.java.com.tungtungsaude.classes_dominio.subClasses.ConsultaEspecializada;
import main.java.com.tungtungsaude.classes_dominio.subClasses.ConsultaRotina;
import main.java.com.tungtungsaude.classes_dominio.subClasses.MedicoEspecialista;
import main.java.com.tungtungsaude.classes_dominio.subClasses.ProcedimentoCirurgico;
import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;
import main.java.com.tungtungsaude.repository.ConsultaRepository;
import main.java.com.tungtungsaude.service.ConsultaService;

@ExtendWith(MockitoExtension.class)
public class ConsultaServiceTest {

    @Mock
    private ConsultaRepository repository;

    @InjectMocks
    private ConsultaService service;

    private Paciente criarPaciente(String id) {
        Paciente paciente = new Paciente();
        paciente.setIdPaciente(id);
        paciente.setCpf("12345678901");
        paciente.setNome("Maria Silva");
        paciente.setDataNascimento(LocalDate.of(1990, 1, 1));
        return paciente;
    }

    private ClinicoGeral criarClinico() {
        return new ClinicoGeral("CRM-1", "Dr. João", "31999999999", "joao@hospital.com");
    }

    private ConsultaRotina criarRotina(LocalDateTime data) {
        return new ConsultaRotina(data, "Check-up", criarClinico(),
                criarPaciente("p1"), Especialidade.CLINICO_GERAL);
    }

    // ---------- Sucesso ----------

    @Test
    public void agendarComSucessoQuandoNinguemTemConflito() {
        Consulta consulta = criarRotina(LocalDateTime.of(2026, 12, 10, 10, 0));
        when(repository.save(any(Consulta.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Consulta salva = service.agendar(consulta);

        assertNotNull(salva);
        assertEquals(SituacaoConsulta.AGENDADA, salva.getStatus());
        verify(repository).save(consulta);
    }

    @Test
    public void agendarCirurgiaComCirurgiao() {
        LocalDateTime data = LocalDateTime.of(2026, 12, 10, 10, 0);
        Cirurgiao cirurgiao = new Cirurgiao("CRM-2", "Dra. Ana", "31988888888", "ana@hospital.com");
        ProcedimentoCirurgico cirurgia = new ProcedimentoCirurgico(
                data, "Apendicectomia", cirurgiao, criarPaciente("p1"),
                Especialidade.CIRURGIA_GERAL, Especialidade.CIRURGIA_GERAL,
                "Jejum de 8h", data, StatusCirurgico.AGENDADO);
        when(repository.save(any(Consulta.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        assertNotNull(service.agendar(cirurgia));
        verify(repository).save(cirurgia);
    }

    @Test
    public void profissionalComDoisAtendimentosNoMesmoHorario() {
        Consulta consulta = criarRotina(LocalDateTime.of(2026, 12, 10, 10, 0));
        when(repository.existsConflitoProfissional(any(), any(), any(), any()))
                .thenReturn(true);

        assertThrows(AtendimentoIndisponivelException.class,
                () -> service.agendar(consulta));
        verify(repository, never()).save(any());
    }

    @Test
    public void pacienteComDoisAtendimentosSimultaneos() {
        Consulta consulta = criarRotina(LocalDateTime.of(2026, 12, 10, 10, 0));
        when(repository.existsConflitoPaciente(any(), any(), any(), any()))
                .thenReturn(true);

        assertThrows(AtendimentoIndisponivelException.class,
                () -> service.agendar(consulta));
        verify(repository, never()).save(any());
    }

    @Test
    public void consultaCanceladaNaoBloqueiaHorario() {
        Consulta consulta = criarRotina(LocalDateTime.of(2026, 12, 10, 10, 0));
        when(repository.save(any(Consulta.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        service.agendar(consulta);

        verify(repository).existsConflitoProfissional(
                eq(consulta.getProfissional()),
                argThat(status -> status != null
                        && status.contains(SituacaoConsulta.AGENDADA)
                        && status.contains(SituacaoConsulta.CONFIRMADA)
                        && status.contains(SituacaoConsulta.EM_ATENDIMENTO)
                        && !status.contains(SituacaoConsulta.CANCELADA)
                        && !status.contains(SituacaoConsulta.CONCLUIDA)
                        && !status.contains(SituacaoConsulta.NAO_COMPARECEU)),
                any(), any());
    }

    // ---------- Compatibilidade ----------

    @Test
    public void especialidadeIncompativel() {
        LocalDateTime data = LocalDateTime.of(2026, 12, 10, 10, 0);
        MedicoEspecialista ortopedista = new MedicoEspecialista(
                "CRM-3", "Dr. Pedro", "31977777777", "pedro@hospital.com",
                Especialidade.ORTOPEDISTA);
        Consulta consulta = new ConsultaEspecializada(
                data, "Consulta cardiológica", ortopedista,
                criarPaciente("p1"), Especialidade.CARDIOLOGISTA);

        assertThrows(ProfissionalIncompativelException.class,
                () -> service.agendar(consulta));
        verify(repository, never()).existsConflitoProfissional(any(), any(), any(), any());
        verify(repository, never()).save(any());
    }

    @Test
    public void procedimentoCirurgicoComNaoCirurgiao() {
        LocalDateTime data = LocalDateTime.of(2026, 12, 10, 10, 0);
        ProcedimentoCirurgico cirurgia = new ProcedimentoCirurgico(
                data, "Apendicectomia", criarClinico(), criarPaciente("p1"),
                Especialidade.CIRURGIA_GERAL, Especialidade.CIRURGIA_GERAL,
                "Jejum de 8h", data, StatusCirurgico.AGENDADO);

        assertThrows(ProfissionalIncompativelException.class,
                () -> service.agendar(cirurgia));
        verify(repository, never()).save(any());
    }

    // ---------- Sala cirúrgica ----------

    private ProcedimentoCirurgico criarCirurgiaComSala(
            LocalDateTime data, SalaCirurgica sala) {
        Cirurgiao cirurgiao = new Cirurgiao("CRM-2", "Dra. Ana", "31988888888", "ana@hospital.com");
        ProcedimentoCirurgico cirurgia = new ProcedimentoCirurgico(
                data, "Apendicectomia", cirurgiao, criarPaciente("p1"),
                Especialidade.CIRURGIA_GERAL, Especialidade.CIRURGIA_GERAL,
                "Jejum de 8h", data, StatusCirurgico.AGENDADO);
        cirurgia.setSalaCirurgica(sala);
        return cirurgia;
    }

    @Test
    public void salaCirurgicaOcupadaNoMesmoPeriodo() {
        LocalDateTime data = LocalDateTime.of(2026, 12, 10, 10, 0);
        ProcedimentoCirurgico cirurgia =
                criarCirurgiaComSala(data, new SalaCirurgica("Sala 1"));
        when(repository.existsConflitoSalaCirurgica(any(), any(), any(), any()))
                .thenReturn(true);

        assertThrows(AtendimentoIndisponivelException.class,
                () -> service.agendar(cirurgia));
        verify(repository, never()).save(any());
    }

    @Test
    public void cirurgiaSemSalaInformadaSegueNormal() {
        LocalDateTime data = LocalDateTime.of(2026, 12, 10, 10, 0);
        ProcedimentoCirurgico cirurgia = criarCirurgiaComSala(data, null);
        when(repository.save(any(Consulta.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        assertNotNull(service.agendar(cirurgia));
        verify(repository, never()).existsConflitoSalaCirurgica(any(), any(), any(), any());
    }

    // ---------- Validação básica ----------

    @Test
    public void dataNulaNaoPodeAgendar() {
        Consulta consulta = criarRotina(LocalDateTime.of(2026, 12, 10, 10, 0));
        consulta.setDataConsulta(null);

        assertThrows(AtendimentoIndisponivelException.class,
                () -> service.agendar(consulta));
        verify(repository, never()).save(any());
    }
}
