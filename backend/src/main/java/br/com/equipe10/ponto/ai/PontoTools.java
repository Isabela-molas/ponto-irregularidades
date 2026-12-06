package br.com.equipe10.ponto.ai;

import br.com.equipe10.ponto.dto.OcorrenciaResponse;
import br.com.equipe10.ponto.dto.RegistroPontoResponse;
import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.service.OcorrenciaService;
import br.com.equipe10.ponto.service.RegistroPontoService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * Ferramentas (@Tool) que a assistente pode chamar sozinha.
 * TODO (Pessoa 4): criar mais ferramentas, ex.: calcularHorasTrabalhadasNoMes, consultarJornada.
 */
@Component
public class PontoTools {

    private final ColaboradorRepository colaboradorRepository;
    private final RegistroPontoService registroPontoService;
    private final OcorrenciaService ocorrenciaService;

    public PontoTools(ColaboradorRepository colaboradorRepository,
                      RegistroPontoService registroPontoService,
                      OcorrenciaService ocorrenciaService) {
        this.colaboradorRepository = colaboradorRepository;
        this.registroPontoService = registroPontoService;
        this.ocorrenciaService = ocorrenciaService;
    }

    @Tool(description = "Lista as batidas de ponto de um colaborador em uma data específica")
    public String consultarBatidasDoDia(
            @ToolParam(description = "Matrícula do colaborador") String matricula,
            @ToolParam(description = "Data no formato AAAA-MM-DD") String data) {
        return colaboradorRepository.findByMatricula(matricula)
                .map(c -> {
                    List<RegistroPontoResponse> batidas = registroPontoService.listarDoDia(c.getId(), LocalDate.parse(data));
                    return batidas.isEmpty() ? "Nenhuma batida registrada em " + data + "." : batidas.toString();
                })
                .orElse("Nenhum colaborador encontrado com a matrícula " + matricula + ".");
    }

    @Tool(description = "Lista as irregularidades (ocorrências) em aberto de um colaborador")
    public String listarIrregularidadesAbertas(@ToolParam(description = "Matrícula do colaborador") String matricula) {
        return colaboradorRepository.findByMatricula(matricula)
                .map(c -> {
                    List<OcorrenciaResponse> lista = ocorrenciaService.listarAbertas(c.getId());
                    return lista.isEmpty() ? "Nenhuma irregularidade em aberto." : lista.toString();
                })
                .orElse("Nenhum colaborador encontrado com a matrícula " + matricula + ".");
    }

    @Tool(description = "Retorna a data de hoje, útil quando a pessoa diz 'hoje' ou 'ontem'")
    public String dataDeHoje() {
        return LocalDate.now().toString();
    }
}
