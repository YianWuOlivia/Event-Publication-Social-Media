package com.olivia.demotest2.ai.chat.manager.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.olivia.demotest2.ai.chat.manager.ChatHistoryStore;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 短期历史消息存储，将消息存储在内存中
 * @author X-L-S
 */
@Component
public class InMemoryChatHistoryStore implements ChatHistoryStore {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String CHAT_HISTORY_KEY_PREFIX = "chat:history:";
    private static final long MESSAGE_EXPIRATION_MINUTES = 15;

    @Override
    public List<ChatMessage> getMessages(String historyMessageId) {
        String key = CHAT_HISTORY_KEY_PREFIX + historyMessageId;
        String message = redisTemplate.opsForValue().get(key);
        List<ChatMessage> messages = fromJson(message);
        if (messages == null) {
            messages = new ArrayList<>();
            String messagesString = toJson(messages);
            redisTemplate.opsForValue().set(key, messagesString, MESSAGE_EXPIRATION_MINUTES, TimeUnit.MINUTES);
        }
        return messages;
    }

    private List<ChatMessage> fromJson(String messageJson) {
        if (messageJson == null || messageJson.isEmpty()) {
            return null;
        }
        return JSON.parseObject(messageJson, new TypeReference<List<ChatMessage>>() {});
    }

    private String toJson(List<ChatMessage> messages) {
        return JSON.toJSONString(messages);
    }

    @Override
    public void updateMessages(String historyMessageId, List<ChatMessage> messages) {
        String key = CHAT_HISTORY_KEY_PREFIX + historyMessageId;
        String messagesString = toJson(messages);
        redisTemplate.opsForValue().set(key, messagesString, MESSAGE_EXPIRATION_MINUTES, TimeUnit.MINUTES);
    }

    @Override
    public void deleteMessages(String historyMessageId) {
        String key = CHAT_HISTORY_KEY_PREFIX + historyMessageId;
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            logger.warn("Delete message {} failed.", historyMessageId, e);
        }
    }
}
//@Component
//public class InMemoryChatHistoryStore implements ChatHistoryStore {
//    private final Logger logger = LoggerFactory.getLogger(getClass());
//
//    // 保存历史消息的 ConcurrentHashMap, 查询、更新、删除操作都通过这个对象来完成
//    private final ConcurrentHashMap<String, List<Message>> messagesByHistoryId = new ConcurrentHashMap<>();
//
//    @Override
//    public List<Message> getMessages(String historyMessageId) {
//        return messagesByHistoryId.computeIfAbsent(historyMessageId, id -> new ArrayList<>());
//    }
//
//    @Override
//    public void updateMessages(String historyMessageId, List<Message> messages) {
//        messagesByHistoryId.put(historyMessageId, messages);
//    }
//
//    @Override
//    public void deleteMessages(String historyMessageId) {
//        try {
//            messagesByHistoryId.remove(historyMessageId);
//        } catch (Exception e) {
//            logger.warn("Delete message {} failed.", historyMessageId);
//        }
//    }
//}
