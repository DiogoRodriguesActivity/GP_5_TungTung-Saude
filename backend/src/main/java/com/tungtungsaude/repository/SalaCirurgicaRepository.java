package main.java.com.tungtungsaude.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import main.java.com.tungtungsaude.classes_dominio.SalaCirurgica;

public interface SalaCirurgicaRepository extends JpaRepository<SalaCirurgica, String> {

    Optional<SalaCirurgica> findByNome(String nome);
}
