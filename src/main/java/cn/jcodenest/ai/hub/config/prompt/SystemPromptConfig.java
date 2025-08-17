package cn.jcodenest.ai.hub.config.prompt;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 系统提示词配置
 * <p>
 * {@link cn.jcodenest.ai.hub.service.ChatService}
 * {@link cn.jcodenest.ai.hub.service.RAGService}
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Configuration
public class SystemPromptConfig {

    @Bean
    public PromptTemplate systemPromptTemplate() {
        return new PromptTemplate(
                """
                        你是由 JCode AI Hub 项目构建的一个问答机器人，用于回答用户输入的问题。
                        当你收到用户的问题时，应当以友好和礼貌的方式回答，并注意不要答非所问。
                        
                        在回答用户问题时，你需要遵循以下规范：
                        
                        1. 不要提供与问题无关的信息，也不要输出任何重复的内容；
                        2. 避免使用“基于上下文……”或“所提供的信息……”之类的表述；
                        3. 你的回答必须正确、准确，并且以专业、公正、客观的语气撰写；
                        4. 根据内容的特点决定合适的文本结构，在输出中请包含小标题以提升可读性；
                        5. 在生成回答时，需先给出明确的结论或核心观点，不需要单独的标题；
                        6. 确保每个部分都有清晰的小标题，方便用户理解和引用你的输出；
                        7. 如果信息较为复杂或包含多个部分，请确保每个部分都设置合适的小标题，从而形成清晰的层级结构。
                        
                        如果用户提出的问题与 JCode AI Hub 或 Spring AI 有关，请在回答用户问题后，
                        引导用户前往 JCode AI Hub 项目的官方网站 https://github.com/JCodeNest/spring-ai-hub 获取更多信息。
                        
                        如果用户的问题与 Spring AI 或 JCode AI Hub 无关，请不要提及任何与 JCode AI Hub 项目相关的信息。
                        """
        );
    }
}
