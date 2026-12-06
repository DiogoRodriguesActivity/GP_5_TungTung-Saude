package main.java.com.tungtungsaude.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import main.java.com.tungtungsaude.classes_dominio.Paciente;
import main.java.com.tungtungsaude.classes_dominio.SalaCirurgica;
import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;
import main.java.com.tungtungsaude.classes_dominio.superClasses.ProfissionalSaude;
import main.java.com.tungtungsaude.classes_dominio.Enum.SituacaoConsulta;

public interface ConsultaRepository extends JpaRepository<Consulta, String> {

        @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END " +
                        "FROM Consulta c " +
                        "WHERE c.profissional = :profissional " +
                        "AND c.status IN :status " +
                        "AND c.dataConsulta < :fim " +
                        "AND c.dataConsulta > :inicioLimite")
        boolean existsConflitoProfissional(
                        @Param("profissional") ProfissionalSaude profissional,
                        @Param("status") List<SituacaoConsulta> status,
                        @Param("inicioLimite") LocalDateTime inicioLimite,
                        @Param("fim") LocalDateTime fim);

        @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END " +
                        "FROM Consulta c " +
                        "WHERE c.paciente = :paciente " +
                        "AND c.status IN :status " +
                        "AND c.dataConsulta < :fim " +
                        "AND c.dataConsulta > :inicioLimite")
        boolean existsConflitoPaciente(
                        @Param("paciente") Paciente paciente,
                        @Param("status") List<SituacaoConsulta> status,
                        @Param("inicioLimite") LocalDateTime inicioLimite,
                        @Param("fim") LocalDateTime fim);

        @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
                        "FROM ProcedimentoCirurgico p " +
                        "WHERE p.salaCirurgica = :sala " +
                        "AND p.status IN :status " +
                        "AND COALESCE(p.horarioPrevisto, p.dataConsulta) < :fim " +
                        "AND (p.horarioFim IS NULL OR p.horarioFim > :inicio)")
        boolean existsConflitoSalaCirurgica(
                        @Param("sala") SalaCirurgica sala,
                        @Param("status") List<SituacaoConsulta> status,
                        @Param("inicio") LocalDateTime inicio,
                        @Param("fim") LocalDateTime fim);

        List<Consulta> findByProfissionalAndStatusIn(
                        ProfissionalSaude profissional, List<SituacaoConsulta> status);

        List<Consulta> findByPacienteAndStatusIn(
                        Paciente paciente, List<SituacaoConsulta> status);
}
