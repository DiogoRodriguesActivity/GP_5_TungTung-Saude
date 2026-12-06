package main.java.com.tungtungsaude.repository;

import main.java.com.tungtungsaude.classes_dominio.superClasses.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultaRepository extends JpaRepository<Consulta, String> {


}