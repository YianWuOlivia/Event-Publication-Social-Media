package com.olivia.demotest2.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "消息列表项")
public class ChatListItem {

    @Schema(description = "会话或群聊的唯一标识")
    private Long id;

    @Schema(description = "会话或群聊类型（PRIVATE: 私聊, GROUP: 群聊）")
    private String type;

    @Schema(description = "对方用户ID（私聊时是用户ID，群聊时是群ID）")
    private Long targetId;

    @Schema(description = "对方名称（私聊时是对方昵称，群聊时是群名）")
    private String targetName;

    @Schema(description = "对方头像URL")
    private String targetAvatar;

    @Schema(description = "最新消息内容")
    private String lastMessage;

    @Schema(description = "最新消息时间")
    private Long lastMessageTimestamp;

    @Schema(description = "未读消息数")
    private Integer unreadCount;

    @Schema(description = "会话是否被删除")
    private Boolean deleted;

    @Schema(description = "创建时间戳")
    private Long createdTimestamp;

    @Schema(description = "是否置顶", example = "true")
    private Boolean isTop = false;

    // 构造函数，可以根据传入的 Conversation 或 GroupMember 来初始化
    public static ChatListItem fromConversation(Conversation conversation) {
        ChatListItem item = new ChatListItem();
        item.setId(conversation.getId());
        item.setType(conversation.getType());
        item.setTargetId(conversation.getTargetId());
        item.setTargetName(conversation.getTargetName());
        item.setTargetAvatar(conversation.getTargetAvatar());
        item.setLastMessage(conversation.getLastMessage());
        item.setLastMessageTimestamp(conversation.getLastMessageTimestamp());
        item.setUnreadCount(conversation.getUnreadCount());
        item.setDeleted(conversation.getDeleted());
        item.setCreatedTimestamp(conversation.getCreatedTimestamp());
        item.setIsTop(conversation.getIsTop());
        return item;
    }

    public static ChatListItem fromGroupMember(GroupMember groupMember) {
        ChatListItem item = new ChatListItem();
        item.setId(groupMember.getGroupChat().getId());
        item.setType("GROUP");
        item.setTargetId(groupMember.getGroupChat().getId());
        item.setTargetName(groupMember.getGroupChat().getGroupName());  // 假设群聊有名称字段
        item.setTargetAvatar(groupMember.getAvatar());
        item.setLastMessage(groupMember.getLastMessage());
        item.setLastMessageTimestamp(groupMember.getLastMessageTimestamp());
        item.setUnreadCount(groupMember.getUnreadCount());
        item.setDeleted(false); // 群聊不会删除，或者根据需求设定
        item.setCreatedTimestamp(groupMember.getCreatedTimestamp());
        item.setIsTop(groupMember.getIsTop());
        return item;
    }
}