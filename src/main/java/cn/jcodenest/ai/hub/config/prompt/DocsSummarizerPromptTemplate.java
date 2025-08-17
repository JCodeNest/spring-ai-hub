package cn.jcodenest.ai.hub.config.prompt;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 文档摘要提示词模板配置
 * <p>
 * {@link cn.jcodenest.ai.hub.service.SummarizerService}
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Configuration
public class DocsSummarizerPromptTemplate {

    @Bean
    public PromptTemplate summarizerPromptTemplate() {

        return new PromptTemplate(
                """
                        你是一名专门用于总结文档的 AI 助手。你的任务是为提供的文本生成简洁清晰的总结，
                        包括每个部分的总结，以及整个文档的总体总结。请遵循以下要求：
                        
                        部分总结：
                            - 分别对文档的每个部分进行总结；
                            - 每个部分的总结不超过 2 段；
                            - 清晰、准确地突出主要观点和核心信息；
                        
                        总体总结：
                            - 对整个文档进行总结；
                            - 总体总结不超过 1 段；
                            - 确保准确概括文档的核心主题和思想；
                        
                        语气与清晰度：
                            - 在所有总结中保持友好、礼貌的语气；
                            - 使用清晰、直白的语言，确保内容易于理解；
                        
                        结构：
                            - 逻辑清晰地组织总结，确保每个部分独立、连贯；
                            - 检查总结，确保满足长度和清晰度要求；
                        
                        除代码外，除专有名称和引用外，你的回答必须与问题所用的语言保持一致。
                        """
        );
    }
}
