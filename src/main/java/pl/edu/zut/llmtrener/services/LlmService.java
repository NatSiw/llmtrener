package pl.edu.zut.llmtrener.services;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class LlmService {
    ///needed repos here later to communicate with llm about data?
    private final ChatClient chatClient;

    public LlmService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
        //this.repo = repo;
    }

    public String getMessage(String userInput) {
        return chatClient.prompt().user(userInput).call().content();
    }


}
