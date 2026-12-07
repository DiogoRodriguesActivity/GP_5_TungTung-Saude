package main.java.com.tungtungsaude.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import main.java.com.tungtungsaude.repository.ApiRegistroRepository;

@Component
public class ApiRegistroInicializador implements CommandLineRunner {

    private final ApiRegistroRepository registros;

    public ApiRegistroInicializador(ApiRegistroRepository registros) {
        this.registros = registros;
    }

    @Override
    public void run(String... args) {
        if (!registros.estaVazio()) {
            return;
        }

        inserir("pacientes", map("id", "IWK3MFG", "nome", "Julio Cesar",
                "cpf", "109.284.820-32", "dataNascimento", "02/10/2007",
                "telefone", "31925122431", "endereco", "Alameda das Alamedas",
                "acompanhante", ""));
        inserir("pacientes", map("id", "P1L4KGN", "nome", "Carla Viana",
                "cpf", "129.261.523-12", "dataNascimento", "10/02/1987",
                "telefone", "31967125563", "endereco", "Rua das Ruas",
                "acompanhante", ""));

        inserir("profissionais", map("id", "OI2034R", "nome", "Augusto Silva Santos",
                "tipo", "MEDICO_ESPECIALISTA", "especialidade", "OTORRINOLARINGOLOGISTA",
                "crm", "000011", "email", "augusto.silvasantos@gmail.com", "disponibilidade", true));
        inserir("profissionais", map("id", "OI3023K", "nome", "Josiane Ferreira Cardoso",
                "tipo", "MEDICO_ESPECIALISTA", "especialidade", "NEUROLOGISTA",
                "crm", "000021", "email", "josiane.ferreiracardoso@gmail.com", "disponibilidade", true));

        inserir("quartos", map("id", "JAKAOQR", "numeroIdentificacao", "#1023",
                "andar", "2", "capacidadeMaxima", 10, "capacidadeAtual", 0,
                "situacaoAtual", "Disponivel"));
        inserir("quartos", map("id", "IJGIPAT", "numeroIdentificacao", "#3519",
                "andar", "1", "capacidadeMaxima", 2, "capacidadeAtual", 1,
                "situacaoAtual", "Ocupado"));

        inserir("consultas", map("id", "O1P4KSDL", "pacienteId", "IWK3MFG",
                "profissionalId", "OI2034R", "data", "11/09/2026",
                "horario", "14:00", "motivo", "Surdez momentanea",
                "observacaoMedica", "", "status", "AGENDADA", "tipo", "ESPECIALIZADA"));
        inserir("consultas", map("id", "Q01OEJKS", "pacienteId", "P1L4KGN",
                "profissionalId", "OI3023K", "data", "10/09/2026",
                "horario", "09:30", "motivo", "Dor de cabeca",
                "observacaoMedica", "", "status", "AGENDADA", "tipo", "ESPECIALIZADA"));

        inserir("internacoes", map("id", "1OAJFoAs", "pacienteId", "IWK3MFG",
                "profissionalId", "OI2034R", "quartoId", "IJGIPAT",
                "dataEntrada", "11/09/2026", "dataPrevistaAlta", "15/09/2026",
                "dataEfetivaAlta", "", "observacaoMedica", "Paciente em observacao"));

        inserir("historicos", map("id", "10AkAm9", "data", "11/09/2026",
                "pacienteId", "IWK3MFG", "profissionalId", "OI2034R",
                "resumo", "Atendimento registrado no sistema"));
        inserir("historicos", map("id", "QokJ87H", "data", "10/09/2026",
                "pacienteId", "P1L4KGN", "profissionalId", "OI3023K",
                "resumo", "Atendimento registrado no sistema"));
    }

    private void inserir(String tipo, Map<String, Object> dados) {
        registros.salvar(tipo, dados);
    }

    private static Map<String, Object> map(Object... pares) {
        Map<String, Object> resultado = new LinkedHashMap<>();
        for (int i = 0; i < pares.length; i += 2) {
            resultado.put(String.valueOf(pares[i]), pares[i + 1]);
        }
        return resultado;
    }
}
