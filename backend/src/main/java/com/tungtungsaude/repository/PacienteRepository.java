package main.java.com.tungtungsaude.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import main.java.com.tungtungsaude.classes_dominio.Paciente;

public interface PacienteRepository extends JpaRepository<Paciente, String> {

    Optional<Paciente> findByCpf(String cpf);

    boolean existsByCpf(String cpf);
}
