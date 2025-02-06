package com.olivia.demotest2.ai.chat.factory;

import com.olivia.demotest2.ai.chat.manager.ChatHistory;
import com.olivia.demotest2.ai.chat.manager.ChatHistoryStore;
import com.olivia.demotest2.ai.chat.manager.impl.MessageWindowChatHistory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ChatHistoryFactory {

    private final ChatHistoryStore chatHistoryStore;

    @Autowired
    public ChatHistoryFactory(ChatHistoryStore chatHistoryStore) {
        this.chatHistoryStore = chatHistoryStore;
    }

    public ChatHistory createMessageWindowChatHistory(String historyMessageId) {
        return new MessageWindowChatHistory(historyMessageId,chatHistoryStore);
    }
}
