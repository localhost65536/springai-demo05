package cn.king.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;

/**
 * @author: wjl@king.cn
 * @time: 2026/3/20
 * @version: 1.0.0
 * @description:
 */
@Configuration
public class ChatConfig {

    /**
     * 向 IOC 容器注入 VectorStore (向量数据库), 具体实现是 SimpleVectorStore,
     * 它使用 OpenAiEmbeddingModel 来把文本转成向量
     */
    @Bean
    public VectorStore vectorStore(OpenAiEmbeddingModel openAiEmbeddingModel) {
        return SimpleVectorStore.builder(openAiEmbeddingModel).build();
    }

    // 记忆如何存储. 测试时使用内存存储,生产环境存库
    @Bean
    public ChatMemoryRepository chatMemoryRepository() {
        return new InMemoryChatMemoryRepository();
    }

    // 记忆如何管理.
    @Bean
    public ChatMemory chatMemory(ChatMemoryRepository chatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                // 使用内存存储
                .chatMemoryRepository(chatMemoryRepository)
                // 仅保留最近 20 条消息，避免上下文无限增长
                .maxMessages(20)
                .build();
    }

    // 与模型交互的客户端
    @Bean
    public ChatClient pdfChatClient(OpenAiChatModel model, ChatMemory chatMemory, VectorStore vectorStore) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model("qwen3.5-plus")
                .temperature(0.8)
                .build();

        return ChatClient
                .builder(model)
                .defaultOptions(options)
                .defaultSystem("请根据上下文回答问题,遇到上下文没有的问题,不要随意编造")
                .defaultAdvisors(
                        // 日志
                        new SimpleLoggerAdvisor(),
                        // 记忆管理
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        QuestionAnswerAdvisor
                                // 向量库
                                .builder(vectorStore)
                                // 向量检索的请求参数
                                .searchRequest(SearchRequest.builder()
                                        // 相似度阈值
                                        .similarityThreshold(0.6d)
                                        // 返回的文档片段数量
                                        .topK(2).build())
                                .build()
                )
                .build();
    }


}
