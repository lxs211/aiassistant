package com.it.aiassistant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.it.aiassistant.entity.ChatMessage;
import com.it.aiassistant.mapper.ChatMessageMapper;
import com.it.aiassistant.service.ChatMessageService;
import org.springframework.stereotype.Service;

@Service
public class ChatMessageServiceImpl  extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {
}
