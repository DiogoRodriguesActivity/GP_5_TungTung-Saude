package classes_dominio;

import org.junit.jupiter.api.Test;

import main.java.com.tungtungsaude.classes_dominio.Exceptions.QuartoSemVagasException;
import static org.junit.jupiter.api.Assertions.*;
import main.java.com.tungtungsaude.classes_dominio.*;

public class GerenciadorInternacoesTest {

    private Paciente criarPaciente(String idPaciente){
        Paciente paciente = new Paciente();
        paciente.setIdPaciente(idPaciente);
        paciente.setHistorico(new Historico());
        return paciente;
    }

    private GerenciadorInternacoes criarGerenciador(){
        GerenciadorInternacoes gerenciador = new GerenciadorInternacoes();
        gerenciador.adicionarQuarto(new Quarto("101", "1", 2));
        gerenciador.adicionarQuarto(new Quarto("102", "1", 1));
        return gerenciador;
    }

    // ---------- Vagas e capacidade ----------

    @Test
    public void quartoNovoComecaComTodasAsVagas(){
        Quarto quarto = new Quarto("101", "1", 3);

        assertEquals(3, quarto.getVagasDisponiveis());
        assertEquals(0, quarto.getCapacidadeAtual());
        assertTrue(quarto.VerificarDisponibilidade());
    }

    @Test
    public void internacaoOcupaUmaVaga(){
        GerenciadorInternacoes gerenciador = criarGerenciador();

        gerenciador.internarPaciente(criarPaciente("PAC1"), "CON1", "101", null, "");

        Quarto quarto = gerenciador.buscarQuarto("101");
        assertEquals(1, quarto.getCapacidadeAtual());
        assertEquals(1, quarto.getVagasDisponiveis());
    }

    @Test
    public void quartoAceitaPacientesAteACapacidadeMaxima(){
        GerenciadorInternacoes gerenciador = criarGerenciador();

        gerenciador.internarPaciente(criarPaciente("PAC1"), "CON1", "101", null, "");
        gerenciador.internarPaciente(criarPaciente("PAC2"), "CON2", "101", null, "");

        Quarto quarto = gerenciador.buscarQuarto("101");
        assertEquals(2, quarto.getCapacidadeAtual());
        assertEquals(0, quarto.getVagasDisponiveis());
        assertFalse(quarto.VerificarDisponibilidade());
    }

    @Test
    public void naoPermiteInternarAcimaDaCapacidade(){
        GerenciadorInternacoes gerenciador = criarGerenciador();
        gerenciador.internarPaciente(criarPaciente("PAC1"), "CON1", "102", null, "");

        assertThrows(QuartoSemVagasException.class, () -> {
            gerenciador.internarPaciente(criarPaciente("PAC2"), "CON2", "102", null, "");
        });

        assertEquals(1, gerenciador.buscarQuarto("102").getCapacidadeAtual());
        assertFalse(gerenciador.pacienteInternado("PAC2"));
    }

    // ---------- Entrada e alta ----------

    @Test
    public void internacaoRegistraEntrada(){
        GerenciadorInternacoes gerenciador = criarGerenciador();

        Internacao internacao = gerenciador.internarPaciente(criarPaciente("PAC1"), "CON1", "101", null, "Em observação");

        assertEquals("PAC1", internacao.getIdPaciente());
        assertEquals("CON1", internacao.getIdConsulta());
        assertEquals("101", internacao.getIdQuarto());
        assertNotNull(internacao.getDataEntrada());
        assertNull(internacao.getAltaEfetiva());
        assertTrue(internacao.estaAtiva());
    }

    @Test
    public void altaRegistraDataDeSaida(){
        GerenciadorInternacoes gerenciador = criarGerenciador();
        Paciente paciente = criarPaciente("PAC1");
        gerenciador.internarPaciente(paciente, "CON1", "101", null, "");

        Internacao internacao = gerenciador.darAlta(paciente);

        assertNotNull(internacao.getAltaEfetiva());
        assertFalse(internacao.estaAtiva());
        assertFalse(gerenciador.pacienteInternado("PAC1"));
    }

    @Test
    public void altaLiberaVagaDoQuarto(){
        GerenciadorInternacoes gerenciador = criarGerenciador();
        Paciente paciente = criarPaciente("PAC1");
        gerenciador.internarPaciente(paciente, "CON1", "102", null, "");
        assertFalse(gerenciador.buscarQuarto("102").VerificarDisponibilidade());

        gerenciador.darAlta(paciente);

        Quarto quarto = gerenciador.buscarQuarto("102");
        assertEquals(0, quarto.getCapacidadeAtual());
        assertEquals(1, quarto.getVagasDisponiveis());
        assertTrue(quarto.VerificarDisponibilidade());
    }

    @Test
    public void naoPermiteAltaDePacienteNaoInternado(){
        GerenciadorInternacoes gerenciador = criarGerenciador();

        assertThrows(IllegalStateException.class, () -> {
            gerenciador.darAlta(criarPaciente("PAC1"));
        });
    }

    // ---------- Internações simultâneas ----------

    @Test
    public void naoPermiteInternacaoSimultaneaDoMesmoPaciente(){
        GerenciadorInternacoes gerenciador = criarGerenciador();
        Paciente paciente = criarPaciente("PAC1");
        gerenciador.internarPaciente(paciente, "CON1", "101", null, "");

        assertThrows(IllegalStateException.class, () -> {
            gerenciador.internarPaciente(paciente, "CON2", "102", null, "");
        });

        assertEquals(0, gerenciador.buscarQuarto("102").getCapacidadeAtual());
    }

    @Test
    public void pacientePodeSerInternadoDeNovoDepoisDaAlta(){
        GerenciadorInternacoes gerenciador = criarGerenciador();
        Paciente paciente = criarPaciente("PAC1");
        gerenciador.internarPaciente(paciente, "CON1", "101", null, "");
        gerenciador.darAlta(paciente);

        Internacao nova = gerenciador.internarPaciente(paciente, "CON2", "102", null, "");

        assertTrue(nova.estaAtiva());
        assertTrue(gerenciador.pacienteInternado("PAC1"));
    }

    // ---------- Histórico ----------

    @Test
    public void historicoGuardaEntradaSaidaEQuarto(){
        GerenciadorInternacoes gerenciador = criarGerenciador();
        Paciente paciente = criarPaciente("PAC1");
        gerenciador.internarPaciente(paciente, "CON1", "101", null, "");
        gerenciador.darAlta(paciente);
        gerenciador.internarPaciente(paciente, "CON2", "102", null, "");

        assertEquals(2, gerenciador.buscarHistorico("PAC1").size());

        Internacao primeira = gerenciador.buscarHistorico("PAC1").get(0);
        assertEquals("101", primeira.getIdQuarto());
        assertNotNull(primeira.getDataEntrada());
        assertNotNull(primeira.getAltaEfetiva());

        Internacao segunda = gerenciador.buscarHistorico("PAC1").get(1);
        assertEquals("102", segunda.getIdQuarto());
        assertNull(segunda.getAltaEfetiva());

        assertEquals(2, paciente.getHistorico().getInternacoes().size());
    }

    @Test
    public void historicoDeUmPacienteNaoMisturaComOutro(){
        GerenciadorInternacoes gerenciador = criarGerenciador();
        gerenciador.internarPaciente(criarPaciente("PAC1"), "CON1", "101", null, "");
        gerenciador.internarPaciente(criarPaciente("PAC2"), "CON2", "101", null, "");

        assertEquals(1, gerenciador.buscarHistorico("PAC1").size());
        assertEquals(1, gerenciador.buscarHistorico("PAC2").size());
        assertEquals(2, gerenciador.getInternacoes().size());
    }
}