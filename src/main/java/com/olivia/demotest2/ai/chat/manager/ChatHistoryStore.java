package com.olivia.demotest2.ai.chat.manager;



import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;

import java.util.List;

/**
 * 负责历史消息存储的接口
 * 根据 ChatHistory ID 来管理消息
 * @author X-L-S
 */
public interface ChatHistoryStore {

    List<ChatMessage> getMessages (String historyMessageId);

    void updateMessages (String historyMessageId, List<ChatMessage> messages);

    void deleteMessages (String historyMessageId);
}
