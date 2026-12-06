package br.com.equipe10.ponto.controller;

import br.com.equipe10.ponto.ai.AssistenteService;
import br.com.equipe10.ponto.dto.ChatRequest;
import br.com.equipe10.ponto.dto.ChatResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final AssistenteService service;

    public ChatController(AssistenteService service) {
        this.service = service;
    }

    @PostMapping
    public ChatResponse conversar(@RequestBody @Valid ChatRequest req) {
        return service.conversar(req);
    }
}
