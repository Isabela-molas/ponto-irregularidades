package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.dto.OcorrenciaResponse;
import br.com.equipe10.ponto.service.OcorrenciaService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ocorrencias")
public class OcorrenciaController {

    private final OcorrenciaService service;

    public OcorrenciaController(OcorrenciaService service) {
        this.service = service;
    }

    /** Lista irregularidades em aberto (opcionalmente de um colaborador). */
    @GetMapping
    public List<OcorrenciaResponse> listarAbertas(@RequestParam(required = false) Long colaboradorId) {
        return service.listarAbertas(colaboradorId);
    }

    @PatchMapping("/{id}/resolver")
    public OcorrenciaResponse resolver(@PathVariable Long id) {
        return service.resolver(id);
    }
}
