package com.example.mcpdemo.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Slf4j
@Configuration
public class SpringAiConfig {

    @Value("${app.environment-name:UNKNOWN}")
    private String environmentName;

    @Value("${spring.profiles.active:local}")
    private String activeProfile;

    @Value("${spring.ai.openai.chat.options.model:openrouter/free}")
    private String cloudModel;

    @Bean
    @Primary
    public ChatModel primaryChatModel(
            ObjectProvider<OllamaChatModel> ollamaChatModelProvider,
            ObjectProvider<OpenAiChatModel> openAiChatModelProvider) {
 
        log.info("[SPRING AI CONFIG] Đang chọn ChatModel cho Profile active: '{}'", activeProfile);
 
        if ("cloud".equalsIgnoreCase(activeProfile)) {
            OpenAiChatModel openAiModel = openAiChatModelProvider.getIfAvailable();
            if (openAiModel != null) {
                log.info("[SPRING AI CONFIG] -> Đã kích hoạt OpenAiChatModel (Cloud)");
                return openAiModel;
            }
        }
 
        // Mặc định hoặc profile local: ưu tiên OllamaChatModel
        OllamaChatModel ollamaModel = ollamaChatModelProvider.getIfAvailable();
        if (ollamaModel != null) {
            log.info("[SPRING AI CONFIG] -> Đã kích hoạt OllamaChatModel (Local)");
            return ollamaModel;
        }
 
        // Fallback: nếu Ollama không khả dụng thì dùng OpenAiChatModel
        OpenAiChatModel fallbackOpenAi = openAiChatModelProvider.getIfAvailable();
        if (fallbackOpenAi != null) {
            log.info("[SPRING AI CONFIG] -> Fallback kích hoạt OpenAiChatModel");
            return fallbackOpenAi;
        }
 
        throw new IllegalStateException("Không tìm thấy ChatModel khả dụng cho profile: " + activeProfile);
    }
 
    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        log.info("=======================================================================");
        log.info("   ĐANG KHỞI TẠO SPRING AI CHATCLIENT CHO MÔI TRƯỜNG: {}   ", environmentName);
        log.info("   ChatModel implementation class: {}", chatModel.getClass().getName());
        log.info("=======================================================================");
 
        ChatClient.Builder builder = ChatClient.builder(chatModel);
 
        // Áp dụng model & maxTokens an toàn khi ở profile cloud để không vọt hạn ngạch hoặc gửi model null
        if ("cloud".equalsIgnoreCase(activeProfile)) {
            log.info("[SPRING AI CONFIG] Áp dụng defaultOptions: model={}, maxTokens=2000, temperature=0.3 cho Profile Cloud", cloudModel);
            builder.defaultOptions(OpenAiChatOptions.builder()
                    .model(cloudModel)
                    .maxTokens(2000)
                    .temperature(0.3));
        }
 
        return builder.build();
    }
}
