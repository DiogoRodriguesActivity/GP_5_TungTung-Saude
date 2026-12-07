package main.java.com.tungtungsaude.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import main.java.com.tungtungsaude.classes_dominio.Quarto;

public interface QuartoRepository extends JpaRepository<Quarto, String> {
}
