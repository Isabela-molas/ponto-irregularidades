package br.com.equipe10.ponto.repository;

import br.com.equipe10.ponto.model.Colaborador;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColaboradorRepository extends JpaRepository<Colaborador, Long> {
    boolean existsByMatricula(String matricula);
    boolean existsByCpf(String cpf);
    Optional<Colaborador> findByMatricula(String matricula);
}
