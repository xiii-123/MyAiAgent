package com.wyh.myaiagent.app;

import com.wyh.myaiagent.advisor.MyLoggerAdvisor;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LoveApp {
    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
            "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";
    private final ChatClient chatClient;
    private final ChatModel chatModel;

    public LoveApp(ChatModel dashScopeChatModel) {
        this.chatModel = dashScopeChatModel;
        // 1. 显式创建内存型记忆仓库（新版推荐，替代隐式默认值）
        InMemoryChatMemoryRepository memoryRepository = new InMemoryChatMemoryRepository();

        // 2. 构建窗口式聊天记忆（绑定仓库，明确窗口大小）
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(memoryRepository) // 显式指定仓库，避免隐式依赖
                .maxMessages(10) // 保留最近10条消息
                .build();

        // 3. 构建记忆顾问（核心：关联chatMemory）
        MessageChatMemoryAdvisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory)
                .build();

        // 4. 构建ChatClient，注入记忆顾问
        chatClient = ChatClient.builder(dashScopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(memoryAdvisor) // 注入记忆顾问，实现上下文关联
                .build();
    }

    public String doChat(String message, String chatId){
        // 5. 调用时指定CONVERSATION_ID，区分不同用户/会话的上下文
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .chatResponse();

        String content = chatResponse.getResult().getOutput().getText();
        log.info("chatId: {}, content: {}", chatId, content);
        return content;
    }


    /**
     * RAG增强 - 使用 QuestionAnswerAdvisor
     */
    @Resource
    private VectorStore vectorStore;

    public String doChatWithRAG(String message, String chatId) {
        // 手动实现 RAG：搜索相关文档并添加到上下文
        log.info("Searching for relevant documents for query: {}", message);
        var searchRequest = SearchRequest.builder()
                .query(message)
                .topK(3)
                .similarityThreshold(0.5)
                .build();
        var documents = vectorStore.similaritySearch(searchRequest);
        log.info("Found {} relevant documents", documents.size());

        // 构建上下文
        StringBuilder context = new StringBuilder();
        for (var doc : documents) {
            context.append("- ").append(doc.getText()).append("\n");
        }

        // 创建增强后的用户消息
        String enhancedMessage = String.format(
                "用户问题：%s\n\n参考信息：\n%s\n\n请基于以上参考信息回答用户问题：",
                message, context.toString()
        );

        // 使用增强后的消息调用 chat
        return chatClient.prompt()
                .user(enhancedMessage)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
                .advisors(new MyLoggerAdvisor())
                .call()
                .chatResponse()
                .getResult()
                .getOutput()
                .getText();

    }

    @Resource
    private Advisor loveAppRagCloudAdvisor;
    public String doChatWithCloudRAG(String message, String chatId) {
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
                .advisors(new MyLoggerAdvisor())
                .advisors(loveAppRagCloudAdvisor)
                .call()
                .chatResponse();

        String content = chatResponse.getResult().getOutput().getText();
        log.info("chatId: {}, content: {}", chatId, content);
        return content;
    }
}