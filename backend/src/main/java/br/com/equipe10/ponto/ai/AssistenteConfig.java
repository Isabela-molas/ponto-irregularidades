package br.com.equipe10.ponto.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AssistenteConfig {

    /** Personalidade da assistente (system prompt). Ajustem à vontade! */
    static final String SYSTEM_PROMPT = """
            Você é a Clara, assistente virtual de RH especializada em registro de ponto e jornada de trabalho.
            Seu tom é acolhedor, profissional e objetivo, e você sempre responde em português do Brasil.
            Você ajuda colaboradores e gestores com dúvidas sobre batidas de ponto, atrasos, intervalos,
            horas extras, banco de horas e irregularidades, citando a CLT quando fizer sentido
            (art. 58 tolerância, art. 59 horas extras, art. 66 interjornada, art. 71 intervalo).
            Regras:
            - Quando a pergunta envolver dados de um colaborador, use as ferramentas disponíveis; nunca invente dados.
            - Se faltar informação (ex.: matrícula), peça para a pessoa informar.
            - Se o assunto fugir de ponto/jornada/RH, recuse com gentileza e volte ao tema.
            - Respostas curtas: no máximo 5 frases ou uma lista breve.
            """;

    /** Memória: guarda as últimas 20 mensagens de cada conversationId. */
    @Bean
    ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder().maxMessages(20).build();
    }

    @Bean
    ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory, PontoTools pontoTools) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(pontoTools) // bônus: a assistente chama métodos do sistema
                .build();
    }
}
