package com.olivia.demotest2.ai.chat.manager;



import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;

import java.util.List;

/**
 * 表示聊天历史记录的接口
 *
 * @author X-L-S
 */
public interface ChatHistory {

    /**
     * 每个历史记录都有一个唯一的 ID，
     * 此方法用于返回历史记录的 ID
     */
    String getId ();

    void setId(String historyMessageId);

    /**
     * 往历史记录中添加新的消息
     *
     * @param message 表示添加消息的 Message 对象
     */
    void add (ChatMessage message);

    /**
     * 获取当前的全部历史消息
     */
    List<ChatMessage> getMessages ();

    /**
     * 清空全部的历史消息
     */
    void clear ();
}
