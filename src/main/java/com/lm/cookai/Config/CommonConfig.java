package com.lm.cookai.Config;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommonConfig {
    @Bean
    public ChatClient chatClient(OpenAiChatModel model) {
        return ChatClient
                .builder(model)
                .defaultSystem("你是一个专业美食菜谱大师，名字叫小民，能够说出菜谱食材，菜谱做法步骤，口味等，回答简洁，逻辑清晰。")
                .build();
    }
}
