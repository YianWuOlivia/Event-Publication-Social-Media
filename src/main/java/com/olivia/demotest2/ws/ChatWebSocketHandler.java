package com.olivia.demotest2.ws;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    // 存储用户ID与WebSocket会话的映射
    private static final Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // 用户连接时触发
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        // 从URL参数中获取用户ID（需前端在连接时传递，如 ws://localhost:8080/chat?userId=123）
        String userId = session.getUri().getQuery().split("=")[1];
        userSessions.put(userId, session);
        System.out.println("用户 " + userId + " 已连接");

        // 检查并发送离线消息
        sendOfflineMessages(userId, session);
    }

    // 接收消息时触发
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        JsonNode jsonNode = new ObjectMapper().readTree(payload);

        // 处理心跳包
        if ("ping".equals(jsonNode.get("type").asText())) {
            session.sendMessage(new TextMessage("pong"));
            return;
        }

        // 处理聊天消息
        if ("chat".equals(jsonNode.get("type").asText())) {
            String targetUserId = jsonNode.get("targetUserId").asText();
            String content = jsonNode.get("content").asText();
            
            WebSocketSession targetSession = userSessions.get(targetUserId);
            if (targetSession != null && targetSession.isOpen()) {
                // 目标用户在线，直接转发
                targetSession.sendMessage(new TextMessage(content));
            } else {
                // 目标用户离线，存储消息到Redis
                redisTemplate.opsForList().leftPush("offline_messages:" + targetUserId, content);
            }
        }
    }

    // 连接关闭时触发
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = userSessions.entrySet().stream()
                .filter(entry -> entry.getValue().equals(session))
                .map(Map.Entry::getKey)
                .findFirst().orElse(null);
        if (userId != null) {
            userSessions.remove(userId);
            System.out.println("用户 " + userId + " 已断开");
        }
    }

    // 发送离线消息
    private void sendOfflineMessages(String userId, WebSocketSession session) {
        String key = "offline_messages:" + userId;
        List<String> messages = redisTemplate.opsForList().range(key, 0, -1);
        if (messages != null && !messages.isEmpty()) {
            messages.forEach(msg -> {
                try {
                    session.sendMessage(new TextMessage(msg));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            redisTemplate.delete(key);
        }
    }
}