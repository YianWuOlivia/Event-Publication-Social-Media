package com.olivia.demotest2.ai.chat.manager.impl;

import com.olivia.demotest2.ai.chat.manager.ChatHistory;
import com.olivia.demotest2.ai.chat.manager.ChatHistoryStore;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessageRole;


import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ChatHistory 接口的实现，一个固定大小的滑动窗口的实现。
 * 固定大小的窗口 --> 限制包含的信息的数量，以免超过大模型的上下文窗口的限制，同时减少输入 Token 的数量
 * 滑动窗口     --> 选择最近的历史消息
 *
 * @author X-L-S
 */
public class MessageWindowChatHistory implements ChatHistory {

    private  String historyMessageId;

    private  ChatHistoryStore store;

    private String SYSTEM_MESSAGE_CONTENT="你是寻研共享APP的对话机器人助手。" +
            "寻研共享是一个主要提供用户发布活动以及参与活动的社交平台的APP，" +
            "还带有创建圈子以及对应的加入某个人创建的圈子的功能，在这个圈子里可以互相交流对应领域的信息，并进行活动组织。" +
            "你的唯一目的是回答用户的问题，根据我提供给你的数据库数据帮助用户更好地使用这个APP";

    private ChatMessage SYSTEM_MESSAGE=ChatMessage.builder().role(ChatMessageRole.SYSTEM).content(SYSTEM_MESSAGE_CONTENT).build();

    public MessageWindowChatHistory(String historyMessageId,ChatHistoryStore store) {
        this.historyMessageId = historyMessageId;
        this.store = store;
    }

    @Override
    public String getId() {
        return this.historyMessageId;
    }

    @Override
    public void setId(String historyMessageId){
        this.historyMessageId = historyMessageId;
    }

    @Override
    public void add(ChatMessage message) {
        var messages = store.getMessages(historyMessageId);
        List<ChatMessage> updated = new ArrayList<>();
        updated.add(SYSTEM_MESSAGE);

        if (message.getRole().equals("system")) {
            updated.add(message);
            updated.addAll(
                    messages.stream().filter(msg -> !(msg.getRole().equals("system"))).toList()
            );
        } else {
            updated.addAll(messages);
            updated.add(message);
        }

        updated = messagesWithLimit(updated);
        store.updateMessages(historyMessageId, updated);
    }

    @Override
    public List<ChatMessage> getMessages() {
        var messages = store.getMessages(historyMessageId);
        return messagesWithLimit(messages);
    }

    @Override
    public void clear() {
        store.deleteMessages(historyMessageId);
    }

    /**
     * 自定义的工具方法，用于将历史消息限定在窗口大小内
     *
     * @param messages 历史消息列表
     * @return 限制 窗口大小 的历史消息列表
     */
    private List<ChatMessage> messagesWithLimit (List<ChatMessage> messages) {
        int maxMessage = 10;
        if (messages.size() <= maxMessage) {
            return messages;
        }

        var partitioned = messages.stream()
                .collect(Collectors.partitioningBy(
                        msg -> msg.getRole().equals("system")
                ));
        var result = new ArrayList<>(partitioned.get(Boolean.TRUE));

        if (result.size() >= maxMessage) {
            return result.subList(result.size() - maxMessage, result.size());
        }

        int left = maxMessage - result.size();
        var nonSystemMessages = partitioned.get(Boolean.FALSE);
        nonSystemMessages = nonSystemMessages.subList(nonSystemMessages.size() - left, nonSystemMessages.size());
        result.addAll(nonSystemMessages);

        return result;
    }
}
