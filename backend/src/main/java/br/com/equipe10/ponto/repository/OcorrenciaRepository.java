package br.com.equipe10.ponto.repository;

import br.com.equipe10.ponto.model.Ocorrencia;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {
    List<Ocorrencia> findByResolvidaFalse();
    List<Ocorrencia> findByRegistroColaboradorIdAndResolvidaFalse(Long colaboradorId);
}
