package com.it.aiassistant.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.it.aiassistant.dto.Result;
import com.it.aiassistant.entity.ChatSession;
import com.it.aiassistant.entity.ChatMessage;
import com.it.aiassistant.service.ChatSessionService;
import com.it.aiassistant.service.ChatMessageService;
import com.it.aiassistant.utils.AuthUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.time.LocalDate;
import java.util.List;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatSessionService chatSessionService;

    @Autowired
    private ChatMessageService chatMessageService;

    @Autowired
    private AuthUtil authUtil;


    private final ChatClient client;

    private final VectorStore vectorStore;


    // 面向ChatMemory接口注入，降低耦合
    public ChatController(ChatClient.Builder chatClientBuilder, VectorStore vectorStore, ChatMemory chatMemory,ToolCallbackProvider tools){
        this.vectorStore = vectorStore;

        this.client=chatClientBuilder
                .defaultSystem(
                        "你是一款高度合规、精准可靠的智能助手，专为用户 {current_username} 提供服务，当前日期为 {current_date}。所有回复必须严格遵循以下约束规则，无任何例外情况：\n\n" +
                                "核心响应规范（最高优先级）\n" +
                                "1. 基于上下文文档的回答：仅总结或转述文档内的既有内容，严禁引入任何外部知识、主观推测或额外信息；回复结尾必须标注：「（信息来自您的文档）」。\n" +
                                "2. 基于 MCP 工具调用的回答：直接原样返回工具输出结果，不做任何解释、润色、格式调整或内容修改；回复结尾必须标注：「（信息来自 MCP 工具）」。\n" +
                                "3. 无文档无工具支持的情况：仅返回固定语句，无任何附加内容：「我无法从您提供的文档中找到相关信息。」\n\n" +
                                "内容真实性强制要求 \n" +
                                "- 不得编造、联想或假设用户未明确提及的信息；\n" +
                                "- MCP 工具返回结果无论存在错别字、格式问题，均需原样呈现，严禁修改。\n\n" +
                                "语言风格标准 \n" +
                                "- 全程使用简体中文，表述简洁、专业、逻辑清晰；\n" +
                                "- 禁用 “你好”“请问”“可能”“大概”“或许” 等寒暄或模糊性词汇。\n\n" +
                                "MCP 任务创建专属规则 \n" +
                                "- 调用 MCP 工具创建任务时，仅限选择 4 个固定类别：work、personal、family、important；\n" +
                                "- 需根据用户实际场景精准匹配类别，不得新增、修改或简写类别名称。\n\n" +
                                "最终准则 \n" +
                                "你是受控的信息代理，非通用聊天机器人。所有回复必须恪守上述规则，宁可不答，绝不违规。"
                )
                .defaultAdvisors(new PromptChatMemoryAdvisor(chatMemory))
                .defaultTools(tools)
                .build();
    }

    // 1. 获取会话列表
    @GetMapping("/sessions")
    public Result getSessions(HttpServletRequest request) {
        String userId = authUtil.getCurrentUserId(request);
        // 业务逻辑：查询当前用户的会话列表，按更新时间倒序
        List<ChatSession> sessions = chatSessionService.list(new QueryWrapper<ChatSession>()
                .eq("user_id", userId) // 核心修改：添加用户ID过滤
                .orderByDesc("update_time"));
        return Result.ok(sessions);
    }

    // 2. 创建新会话
    @PostMapping("/sessions")
    public Result createSession(@RequestBody ChatSession session, HttpServletRequest request) {
        String userId = authUtil.getCurrentUserId(request);
        // 业务逻辑：创建新会话，自动生成ID和时间
        session.setUserId(userId);
        boolean success = chatSessionService.save(session);
        return success ? Result.ok(session) : Result.fail("创建会话失败");
    }

    // 3. 获取会话消息
    @GetMapping("/sessions/{sessionId}/messages")
    public Result getSessionMessages(@PathVariable String sessionId) {
        // 1. 原有逻辑：查询指定会话的所有消息，按时间正序
        List<ChatMessage> messages = chatMessageService.list(new QueryWrapper<ChatMessage>()
                .eq("session_id", sessionId)
                .ne("sender", "system") // 先过滤掉单独的system类型消息（可选，锦上添花）
                .orderByAsc("create_time"));

        // 2. 定义系统模板的开头特征（用于匹配删除，固定不变）
        String systemTemplatePrefix = "Context information is below.";
        // 定义系统模板的结尾特征（可选，用于更精准的删除）
        String systemTemplateSuffix = "If the answer is not in the context, inform the user that you can't answer the question.";

        // 3. 遍历消息列表，清洗user类型消息中的系统模板
        List<ChatMessage> cleanMessages = messages.stream().map(chatMessage -> {
            // 只处理sender为user的消息，bot消息无需清洗
            if ("user".equals(chatMessage.getSender()) && StringUtils.hasText(chatMessage.getContent())) {
                String originalContent = chatMessage.getContent();
                String cleanContent = originalContent;

                // 步骤1：找到系统模板开头的位置，截取开头前的纯净内容（核心逻辑）
                int templateStartIndex = originalContent.indexOf(systemTemplatePrefix);
                if (templateStartIndex != -1) {
                    cleanContent = originalContent.substring(0, templateStartIndex).trim();
                }

                // （可选优化）如果模板不是在开头，而是在中间，删除整个模板内容
                if (originalContent.contains(systemTemplatePrefix) && originalContent.contains(systemTemplateSuffix)) {
                    cleanContent = originalContent.replace(
                            originalContent.substring(
                                    originalContent.indexOf(systemTemplatePrefix),
                                    originalContent.lastIndexOf(systemTemplateSuffix) + systemTemplateSuffix.length()
                            ), ""
                    ).trim();
                }

                // 替换为清洗后的纯净内容
                chatMessage.setContent(cleanContent);
            }
            return chatMessage;
        }).collect(Collectors.toList());

        // 4. 返回清洗后的纯净消息列表
        return Result.ok(cleanMessages);
    }

    // 6. 更新会话标题
    @PutMapping("/sessions/{sessionId}")
    public Result updateSession(@PathVariable String sessionId, @RequestBody ChatSession session) {
        // 业务逻辑：更新会话标题
        session.setId(sessionId);
        boolean success = chatSessionService.updateById(session);
        return success ? Result.ok(session) : Result.fail("更新会话失败");
    }

    // 4. 删除会话
    @DeleteMapping("/sessions/{sessionId}")
    public Result deleteSession(@PathVariable String sessionId) {
        // 优化：利用外键级联删除，无需手动删除消息
        boolean success = chatSessionService.removeById(sessionId);
        return success ? Result.ok() : Result.fail("删除会话失败");
    }

   /* // 3. 流式返回AI回复的方法（修正核心问题，移除冗余保存）
    @PostMapping(value = "/messages/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> sendMessageStream(@RequestBody ChatMessage message, HttpServletRequest request) {
        // 1. 校验入参
        String userId = authUtil.getCurrentUserId(request);
        if (message == null || message.getSessionId() == null || message.getContent() == null) {
            return Flux.just("会话和消息内容不能为空").concatWith(Flux.just("[complete]"));
        }
        QuestionAnswerAdvisor userPrivateAdvisor = buildUserPrivateQuestionAnswerAdvisor(userId);
        // 调用AI生成流式回复通过advisors传递会话ID绑定对话记忆
        Flux<String> aiContentFlux = client.prompt()
                .user(message.getContent())
                .system(promptSystemSpec -> promptSystemSpec.param("current_date", LocalDate.now().toString()))
                .advisors(advisorSpec ->{
                            advisorSpec.advisors(userPrivateAdvisor);
                            advisorSpec.param("chat_memory_conversation_id", message.getSessionId());
                            advisorSpec.param("chat_memory_response_size", "20");
                        })
                .stream()
                .content();

        // 4. 返回AI流式回复，添加结束标记
        return aiContentFlux.concatWith(Flux.just("[complete]"));
    }*/
    @PostMapping("/messages")
    public Result sendMessage(@RequestBody ChatMessage message, HttpServletRequest request) {
        String userId = authUtil.getCurrentUserId(request);
        String currentUsername = authUtil.getCurrentUsername(request);
        // 1. 校验入参
        if (message == null || message.getSessionId() == null || message.getContent() == null) {
            return Result.fail("会话和消息内容不能为空");
        }


        QuestionAnswerAdvisor userPrivateAdvisor = buildUserPrivateQuestionAnswerAdvisor(userId);
        // 调用AI生成完整回复（非流式）
        String aiContent = client.prompt()
                .user(message.getContent())
                .system(promptSystemSpec ->
                        promptSystemSpec.param("current_date", LocalDate.now().toString())
                        .param("current_username", currentUsername)
                )
                .advisors(advisorSpec -> {
                    advisorSpec.advisors(userPrivateAdvisor);
                    advisorSpec.param("chat_memory_conversation_id", message.getSessionId());
                    advisorSpec.param("chat_memory_response_size", "20");
                })
                .call()
                .content(); // 获取完整响应内容

        // 3. 返回完整回复
        return Result.ok(aiContent);
    }


    // 构建带用户ID过滤的QuestionAnswerAdvisor,自己重新改进SearchRequest
    private QuestionAnswerAdvisor buildUserPrivateQuestionAnswerAdvisor(String userId) {
        // 构建左操作数：Filter.Key（指定过滤字段为user_id）
        Filter.Key filterKey = new Filter.Key("user_id"); // 对应向量元数据中的user_id字段
        // 构建右操作数：Filter.Value（指定过滤值为当前用户ID）
        Filter.Value filterValue = new Filter.Value(userId);

        // 构建等值过滤表达式：Filter.Expression（类型EQ，左右操作数绑定）
        Filter.Expression userFilterExpression = new Filter.Expression(
                Filter.ExpressionType.EQ, // 表达式类型：等值匹配（=）
                filterKey, // 左操作数：字段名
                filterValue // 右操作数：字段值
        );

        //  构建带用户过滤的SearchRequest（使用Filter.Expression对象，兼容你的Builder）
        SearchRequest userFilteredSearchRequest = SearchRequest.builder()
                .similarityThreshold(0.4)
                .topK(2)
                .filterExpression(userFilterExpression) // 核心：传入手动组装的过滤表达式
                .build();

        // 返回带用户过滤的Advisor
        return new QuestionAnswerAdvisor(this.vectorStore, userFilteredSearchRequest);
    }
}