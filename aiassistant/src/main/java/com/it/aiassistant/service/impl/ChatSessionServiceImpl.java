package com.it.aiassistant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.it.aiassistant.entity.ChatMessage;
import com.it.aiassistant.entity.ChatSession;
import com.it.aiassistant.mapper.ChatMessageMapper;
import com.it.aiassistant.mapper.ChatSessionMapper;
import com.it.aiassistant.service.ChatMessageService;
import com.it.aiassistant.service.ChatSessionService;
import org.springframework.stereotype.Service;

@Service
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatSessionService {
}
