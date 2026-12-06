package br.com.equipe10.ponto.model;

import br.com.equipe10.ponto.model.enums.OrigemDeteccao;
import br.com.equipe10.ponto.model.enums.TipoOcorrencia;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Irregularidade detectada por uma regra de negócio ou pelo modelo de ML. */
@Entity
@Table(name = "ocorrencias")
public class Ocorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "registro_id")
    private RegistroPonto registro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoOcorrencia tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrigemDeteccao origemDeteccao;

    @Column(nullable = false, length = 500)
    private String descricao;

    @Column(nullable = false)
    private LocalDateTime criadaEm = LocalDateTime.now();

    @Column(nullable = false)
    private boolean resolvida = false;

    public Ocorrencia() {}

    public Ocorrencia(RegistroPonto registro, TipoOcorrencia tipo, OrigemDeteccao origem, String descricao) {
        this.registro = registro;
        this.tipo = tipo;
        this.origemDeteccao = origem;
        this.descricao = descricao;
    }

    public Long getId() { return id; }
    public RegistroPonto getRegistro() { return registro; }
    public TipoOcorrencia getTipo() { return tipo; }
    public OrigemDeteccao getOrigemDeteccao() { return origemDeteccao; }
    public String getDescricao() { return descricao; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public boolean isResolvida() { return resolvida; }
    public void setResolvida(boolean resolvida) { this.resolvida = resolvida; }
}
