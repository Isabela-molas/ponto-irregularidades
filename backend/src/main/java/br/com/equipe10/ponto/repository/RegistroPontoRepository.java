package br.com.equipe10.ponto.repository;

import br.com.equipe10.ponto.model.RegistroPonto;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroPontoRepository extends JpaRepository<RegistroPonto, Long> {

    /** Última batida do colaborador (usada nas regras de sequência e duplicidade). */
    Optional<RegistroPonto> findTopByColaboradorIdOrderByDataHoraDesc(Long colaboradorId);

    /** Batidas de um período, em ordem (ex.: um dia inteiro). */
    List<RegistroPonto> findByColaboradorIdAndDataHoraBetweenOrderByDataHoraAsc(
            Long colaboradorId, LocalDateTime inicio, LocalDateTime fim);
}
