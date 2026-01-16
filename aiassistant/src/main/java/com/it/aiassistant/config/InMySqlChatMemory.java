package com.it.aiassistant.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.it.aiassistant.entity.ChatMessage;
import com.it.aiassistant.service.ChatMessageService;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 基于MySQL消息表的ChatMemory完整实现（适配ChatMessageService和ChatMessage实体）
 * 对齐消息表字段：session_id、sender、content、create_time
 */
@Component
public class InMySqlChatMemory implements ChatMemory {

    // 注入你的消息服务（操作消息表）
    @Autowired
    private ChatMessageService chatMessageService;

    /**
     * 保存对话消息到MySQL（批量存入）
     * @param conversationId 会话ID（对应消息表session_id）
     * @param messages 待保存的消息列表（Spring AI的Message类型）
     */
    @Override
    public void add(String conversationId, List<Message> messages) {
        // 1. 顶层非空校验，避免无效操作
        if (conversationId == null || CollectionUtils.isEmpty(messages)) {
            return;
        }

        // 2. 组装ChatMessage实体列表（适配你的消息表）
        List<ChatMessage> chatMessages = new ArrayList<>();
        messages.forEach(message -> {
            // 3. 过滤无效消息（空消息、无消息类型、无内容）
            if (message == null || message.getMessageType() == null || !StringUtils.hasText(message.getText())) {
                return;
            }

            // 4. 构建ChatMessage实例，赋值对应字段
            ChatMessage chatMessage = new ChatMessage();
            chatMessage.setSessionId(conversationId); // 绑定会话ID
            chatMessage.setContent(message.getText()); // 消息内容

            // 5. 根据Spring AI的MessageType，映射消息表的sender字段（user/bot）
            String sender = switch (message.getMessageType()) {
                case USER -> "user";         // 用户消息
                case ASSISTANT -> "bot";     // AI（Bot）消息
                case SYSTEM -> "system";     // 系统消息（可选，按需保留）
                default -> null;             // 忽略其他未识别消息类型
            };

            // 6. 过滤无法映射sender的消息，避免存入脏数据
            if (sender == null) {
                return;
            }
            chatMessage.setSender(sender);

            // 7. 加入批量保存列表（create_time由数据库自动填充，无需手动设置）
            chatMessages.add(chatMessage);
        });

        // 8. 批量保存到MySQL数据库（MyBatis-Plus IService默认提供saveBatch方法）
        if (!CollectionUtils.isEmpty(chatMessages)) {
            chatMessageService.saveBatch(chatMessages);
        }
    }

    /**
     * 从MySQL查询指定会话的最新N条消息（用于恢复对话上下文）
     * @param conversationId 会话ID（对应消息表session_id）
     * @param lastN 查询最新的N条消息
     * @return 转换后的Spring AI Message列表（按「旧→新」顺序排列）
     */
    @Override
    public List<Message> get(String conversationId, int lastN) {
        // 1. 入参校验（会话ID为空、查询条数≤0，直接返回空列表）
        if (!StringUtils.hasText(conversationId) || lastN <= 0) {
            return List.of();
        }

        // 2. 基于MyBatis-Plus查询最新的lastN条消息（按create_time倒序）
        List<ChatMessage> chatMessageList = chatMessageService.list(new QueryWrapper<ChatMessage>()
                .eq("session_id", conversationId)        // 匹配会话ID
                .orderByDesc("create_time")              // 倒序查询（最新消息在前）
                .last("limit " + lastN));                // 限制查询条数

        // 3. 无查询结果，返回空列表
        if (CollectionUtils.isEmpty(chatMessageList)) {
            return List.of();
        }

        // 4. 步骤1：将ChatMessage（数据库实体）转换为Spring AI Message（框架所需）
        // 步骤2：反转列表（将倒序查询结果转为「旧→新」的对话顺序，保证上下文连贯）
        List<Message> messageList = chatMessageList.stream()
                .map(chatMessage -> {
                    String sender = chatMessage.getSender();
                    String content = chatMessage.getContent();

                    // 按消息表的sender字段，映射为对应的Spring AI Message类型
                    return switch (sender) {
                        case "user" -> new UserMessage(content);
                        case "bot" -> new AssistantMessage(content);
                        case "system" -> new org.springframework.ai.chat.messages.SystemMessage(content);
                        default -> throw new IllegalArgumentException("未知的消息发送方：" + sender);
                    };
                })
                .collect(Collectors.toList());

        // 反转列表，恢复「旧消息在前，新消息在后」的正确对话顺序
        Collections.reverse(messageList);

        return messageList;
    }

    /**
     * 清空指定会话的所有对话记忆（从MySQL中删除对应记录）
     * @param conversationId 会话ID（对应消息表session_id）
     */
    @Override
    public void clear(String conversationId) {
        // 1. 非空校验，避免删除全表数据
        if (!StringUtils.hasText(conversationId)) {
            return;
        }
        // 2. 删除指定会话的所有消息
        chatMessageService.remove(new QueryWrapper<ChatMessage>()
                .eq("session_id", conversationId));
    }
}