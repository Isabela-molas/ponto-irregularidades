package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.dto.RegistroPontoRequest;
import br.com.equipe10.ponto.dto.RegistroPontoResponse;
import br.com.equipe10.ponto.service.RegistroPontoService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registros")
public class RegistroPontoController {

    private final RegistroPontoService service;

    public RegistroPontoController(RegistroPontoService service) {
        this.service = service;
    }

    /** Bater ponto. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroPontoResponse registrar(@RequestBody @Valid RegistroPontoRequest req) {
        return service.registrar(req);
    }

    /** Ex.: GET /api/registros?colaboradorId=1&data=2026-12-05 */
    @GetMapping
    public List<RegistroPontoResponse> listarDoDia(
            @RequestParam Long colaboradorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return service.listarDoDia(colaboradorId, data);
    }
}
