package br.com.equipe10.ponto.ai;

import br.com.equipe10.ponto.dto.ChatRequest;
import br.com.equipe10.ponto.dto.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;

@Service
public class AssistenteService {

    private final ChatClient chatClient;

    public AssistenteService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public ChatResponse conversar(ChatRequest req) {
        String resposta = chatClient.prompt()
                .user(req.mensagem())
                // mesma conversationId = mesma memória
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, req.conversationId()))
                .call()
                .content();
        return new ChatResponse(req.conversationId(), resposta);
    }
}
