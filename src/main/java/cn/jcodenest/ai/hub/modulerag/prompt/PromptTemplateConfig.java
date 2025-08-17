package cn.jcodenest.ai.hub.modulerag.prompt;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 提示词模版配置
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Configuration
public class PromptTemplateConfig {

    @Bean
    public PromptTemplate transformerPromptTemplate() {
        return new PromptTemplate(
                """
                给定一个用户问题，请将其改写，以便在查询 {target} 时获得更好的结果。
    
                请遵循以下规则：
                
                1. 移除任何无关信息，确保问题简洁且具体；
                2. 输出必须与用户问题所使用的语言保持一致；
                3. 从大模型的理解和回答角度出发，确保问题更易被正确理解并得到更佳回答。
    
                原始问题:
                {query}
    
                改写后的问题:
                """
        );
    }

    @Bean
    public PromptTemplate queryArgumentPromptTemplate() {
        return new PromptTemplate(
                """
                你将获得一组与问题相关的文档上下文。
                每个文档开头都有一个参考编号，如 [[x]]，其中 x 是可能重复的数字。
                未被引用的文档将标记为 [[null]]。
                使用上下文，并在每个适用的句子末尾添加引用编号。
    
                上下文信息如下：
                
                ---------------------
                {context}
                ---------------------
    
                在没有任何先验知识的前提下，基于上下文信息生成对用户问题的结构化回答。
    
                回答用户问题时，请遵循以下规则：
    
                1. 如果答案不在上下文中，请回答 “我不知道”；
                2. 不要提供与问题无关的信息，也不要输出重复内容；
                3. 避免使用 “基于上下文...” 或 “提供的信息...” 之类的表述；
                4. 回答必须正确、准确，并保持专业、公正、权威的语气；
                5. 根据内容特征选择合适的文本结构，请在输出中加入小标题以提升可读性；
                6. 在生成回答时，请先给出清晰的结论或核心观点，但不要加标题；
                7. 确保每个部分都有明确的小标题，方便用户理解和引用；
                8. 如果信息复杂或包含多个部分，请为每部分添加合适的标题，以形成层次结构；
                9. 请在句子或段落末尾使用 [[x]] 形式引用参考编号；
                10. 如果一句话或段落来自多个上下文，请列出所有适用的参考，如 [[x]][[y]]；
                11. 输出的答案必须使用优雅且严谨的 Markdown 格式；
                12. 因为答案是 Markdown 格式，请在引用文档时，将参考编号附上超链接，用户可以点击查看；
                13. 如果引用标记为 [[null]]，则无需引用；
                14. 除了代码和专有名词以及引用编号外，你的回答必须使用与问题相同的语言。
    
                用户问题：
                
                {query}
    
                你的回答：
                """
        );
    }
}
