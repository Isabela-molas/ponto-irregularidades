package br.com.equipe10.ponto.model;

import jakarta.persistence.*;
import java.time.LocalTime;

/**
 * Escala de trabalho (ex.: "Comercial 8h - 08:00 às 17:00").
 * TODO (Pessoa 2): criar JornadaService, JornadaController e DTOs seguindo o modelo do Colaborador.
 */
@Entity
@Table(name = "jornadas")
public class Jornada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private LocalTime horaEntrada;

    @Column(nullable = false)
    private LocalTime horaSaida;

    /** Carga horária diária em minutos (ex.: 480 = 8h). */
    @Column(nullable = false)
    private Integer cargaHorariaDiariaMin;

    /** Intervalo mínimo em minutos (CLT art. 71: 60 min para jornada > 6h). */
    @Column(nullable = false)
    private Integer intervaloMinimoMin = 60;

    /** Tolerância por batida em minutos (CLT art. 58 §1º: 5 min). */
    @Column(nullable = false)
    private Integer toleranciaMin = 5;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalTime getHoraEntrada() { return horaEntrada; }
    public void setHoraEntrada(LocalTime horaEntrada) { this.horaEntrada = horaEntrada; }
    public LocalTime getHoraSaida() { return horaSaida; }
    public void setHoraSaida(LocalTime horaSaida) { this.horaSaida = horaSaida; }
    public Integer getCargaHorariaDiariaMin() { return cargaHorariaDiariaMin; }
    public void setCargaHorariaDiariaMin(Integer v) { this.cargaHorariaDiariaMin = v; }
    public Integer getIntervaloMinimoMin() { return intervaloMinimoMin; }
    public void setIntervaloMinimoMin(Integer v) { this.intervaloMinimoMin = v; }
    public Integer getToleranciaMin() { return toleranciaMin; }
    public void setToleranciaMin(Integer v) { this.toleranciaMin = v; }
}
