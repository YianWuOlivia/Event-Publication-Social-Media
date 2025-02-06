package com.olivia.demotest2.ai.chat.service;


import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.entity.Post;
import com.olivia.demotest2.ai.chat.common.ChatRequest;
import com.olivia.demotest2.ai.chat.common.ChatResponse;
import com.olivia.demotest2.ai.chat.factory.ChatHistoryFactory;
import com.olivia.demotest2.ai.chat.manager.ChatHistory;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionChunk;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessageRole;
import io.reactivex.Flowable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author X-L-S
 */
@RequiredArgsConstructor
@Service
public class ChatHistoryService {


    private final ChatHistoryFactory chatHistoryFactory;

    private final AiService aiService;

    private final AiServiceDB aiServiceDB;

    @PersistenceContext
    private EntityManager entityManager;

    //private final String LANGUAGE_PARSE = "你是自然语言处理专家，加下来我会给你一个用户提问的问题，以及一个意图，即实体，附带上该实体在数据库当中的表结构。你需要抓住这个意图，分析问题当中的条件构造出一个SQL查询语句。注意，你给我的回答只能是一条干净的SQL语句，除了SQL语句以外任何字符都不要有,尤其要注意的是末尾一定不要有分号。还需要注意的是，为了提高覆盖率，减少遗漏，在抓取用户的问题的条件时，不一定只对应一个字段进行查询，比如用户提问编程相关的活动，不仅要根据category分类进行模糊查询，也要根据活动名称进行模糊查询，因为编程相关的活动可能分类是学习，而名称带有编程相关字眼";

    private final String LANGUAGE_PARSE = """
            你是自然语言处理专家。接下来，我将给你一个用户提问的问题，以及多个意图（实体）和这些实体在数据库中的表结构。你需要分析问题中的条件并为每个意图生成对应的 SQL 查询语句。每个 SQL 查询语句之间用分号（;）分隔，且不需要在每个查询末尾加分号。请确保 SQL 查询语句准确并且只有查询语句，不包含其他任何字符或解释。
            还需要注意的是，为了提高覆盖率，减少遗漏，在抓取用户的问题的条件时，不一定只对应一个字段进行查询，比如用户提问编程相关的活动，不仅要根据category分类进行模糊查询，也要根据活动名称进行模糊查询，因为编程相关的活动可能分类是学习，而名称带有编程相关字眼。
            
            用户提问：{input}
            意图和数据库表结构：
            {intentSchema}

            请根据用户提问中的意图，生成 SQL 查询。
            生成结果示例： SELECT * from activities;SELECT * from posts
            """;

    private final String DATABASE_PROMPT = """
            "+前面是用户提问的问题，接下来会附带上寻研共享APP系统数据库当中的相关数据，请根据用户的问题结合以下数据进行回答，另外有几个需要注意的点：
            1.数据库设计当中的一些id是前台不可见的，如userId，这些数据对用户来说是不存在的，比如若是一个活动又用户“Tom”创建，他在数据库的userId为2，我们不可以告诉用户说这个活动由用户2创建的，这很奇怪；
            2.我给你的数据库数据显然是没那么'人性化‘的，它只是key和value顺序拼接而成的串，你需要把它转化成'人性化‘的形式，添加一些人性化的衔接语句或者是词语，比如在时间前面加上‘活动的举办时间是：’，活动相关描述在数据库的字段是‘description’，要自己转化成流畅的语句陈述
            3.对于帖子的‘content’字段，表示帖子的文章内容，不要直接原文放出来，那样太长了，你自行做一定的总结归纳
            接下来是数据库相关数据：
            """;

    //活动表结构
    private final String ACTIVITY_TABLE_SCHEMA= """
            create table activities
            (
                id                   bigint auto_increment
                    primary key,
                title                varchar(255)                       not null,  
                description          text                               not null,
                category             varchar(255)                       not null,
                start_time           datetime                           not null,
                end_time             datetime                           not null,
                location             varchar(255)                       not null,
                creator_id           bigint                             not null,
                created_time         datetime default CURRENT_TIMESTAMP null,
                updated_time         datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
                max_participants     int                                not null,
                current_participants int      default 0                 null
            );            
            """;

    //活动表结构
    private final String POST_TABLE_SCHEMA= """
            create table posts
            (
                id         bigint auto_increment
                    primary key,
                title      varchar(255)                       not null,
                content    varchar(255)                       null,
                user_id    bigint                             not null,
                tags       varchar(255)                       null,
                images     varchar(255)                       null,
                views      int      default 0                 null,
                likes      int      default 0                 null,
                created_at datetime default CURRENT_TIMESTAMP null,
                updated_at datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
                address    varchar(255)                       null,
                event_date datetime                           null
            )
                engine = InnoDB;
            """;


    private final Logger logger = LoggerFactory.getLogger(getClass());


    public SseEmitter chatSse(ChatRequest request, String historyMessageId) {
        String input = request.input();
        var userMessage = ChatMessage.builder().role(ChatMessageRole.USER).content(input).build();
        if(input.matches(".*活动.*") || input.matches(".*圈子.*") || input.matches(".*帖子.*")) {
            input += DATABASE_PROMPT;

            Map<String, String> intentSchemaMap = new HashMap<>();

            if (input.matches(".*活动.*")) {
                intentSchemaMap.put("活动", ACTIVITY_TABLE_SCHEMA);
            }
            if (input.matches(".*帖子.*")) {
                intentSchemaMap.put("帖子", POST_TABLE_SCHEMA);
            }

            // 调用优化后的 inputParse 方法，只生成一次 SQL
            String[] sqls = inputParse(input, intentSchemaMap);

            // 根据生成的 SQL 查询活动和帖子数据
            if (input.matches(".*活动.*")) {
                for (String sql : sqls) {
                    sql = sql.trim();
                    if (sql.matches(".*activities.*")) {
                        List<Activity> activities = executeActivitySQL(sql);
                        String activitiesString = activities.toString();
                        input += "活动数据：" + activitiesString + ";";
                        break;
                    }
                }
            }
            if (input.matches(".*帖子.*")) {
                for (String sql : sqls) {
                    sql = sql.trim();
                    if (sql.matches(".*posts.*")) {
                        List<Post> posts = executePostSQL(sql);
                        String postsString = posts.toString();
                        input += "帖子数据：" + postsString + ";";
                        break;
                    }
                }
            }
            userMessage.setContent(input);
        }
        List<ChatMessage> messages;

        // 获取聊天历史，如果存在历史消息
        ChatHistory chatHistory = historyMessageId != null ?
                chatHistoryFactory.createMessageWindowChatHistory(historyMessageId) : null;

        if (chatHistory != null) {
            chatHistory.add(userMessage);  // 添加用户消息到历史记录
            messages = chatHistory.getMessages();
            logger.info("Add message \"{}\" to History", userMessage.getContent());
        } else {
            messages = List.of(userMessage);  // 没有历史记录时，仅存储当前消息
            logger.info("Chat history is null");
        }

        // 创建 SSE Emitter 用于实时推送消息到前端
        SseEmitter emitter = new SseEmitter();
        StringBuilder botResponse = new StringBuilder();  // 用于拼接完整的模型回复

        try {
            // 调用 AI 服务进行流式请求
            Flowable<ChatCompletionChunk> flowableResponse = aiServiceDB.doStreamRequest(messages);

            // 处理流中的每个数据片段
            flowableResponse.doOnNext(modelData -> {
                        // 每次接收到流数据时更新消息历史
                        String content = modelData.getChoices().get(0).getMessage().getContent().toString();
                        if (content != null) {
                            // 将生成的内容拼接到完整回复中
                            botResponse.append(content);

                            // 将实时生成的内容推送到前端
                            try {
                                emitter.send(SseEmitter.event().data(content));
                            } catch (IOException e) {
                                emitter.completeWithError(e);  // 错误时关闭连接
                            }
                        }
                    })
                    .doOnComplete(() -> {
                        // 当流结束时，将完整的回复作为一个整体的 ChatMessage 放入 messages 中
                        String completeResponse = botResponse.toString();
                        if (!completeResponse.isEmpty()) {
                            ChatMessage botMessage = ChatMessage.builder().role(ChatMessageRole.ASSISTANT).content(completeResponse).build();
                            messages.add(botMessage);  // 添加完整的回复到消息集合
                            if (chatHistory != null) {
                                chatHistory.add(botMessage);  // 如果有聊天历史，添加到历史记录中
                            }
                        }
                        emitter.complete();  // 流结束，关闭 SSE 连接
                    })
                    .doOnError(emitter::completeWithError)  // 处理错误并关闭连接
                    .subscribe();  // 开始处理流

        } catch (Exception e) {
            emitter.completeWithError(new RuntimeException("Error processing the AI request", e));
        }

        return emitter;  // 返回 SseEmitter，前端将通过 SSE 接收流数据
    }


    private String[] inputParse(String input, Map<String, String> intentSchemaMap) {
        // 拼接用户提问和多个意图及其表结构信息
        StringBuilder inputBuilder = new StringBuilder("用户提问：" + input + "\n");

        // 将多个意图和对应的表结构加入到输入中
        StringBuilder intentSchemaBuilder = new StringBuilder();
        for (Map.Entry<String, String> entry : intentSchemaMap.entrySet()) {
            String intent = entry.getKey();
            String tableSchema = entry.getValue();
            intentSchemaBuilder.append("意图：").append(intent).append("\n")
                    .append("数据库表结构：").append(tableSchema).append("\n");
        }

        // 将意图和表结构拼接到输入字符串中
        String finalInput = inputBuilder.append("意图和数据库表结构：\n").append(intentSchemaBuilder.toString()).toString();

        // 使用新的输入创建最终的 prompt
        String prompt = LANGUAGE_PARSE.replace("{input}", input).replace("{intentSchema}", finalInput);

        // 调用大模型生成 SQL 查询
        ChatMessage sql = aiServiceDB.doRequest(LANGUAGE_PARSE, prompt);

        // 获取大模型返回的多个 SQL 查询语句（以分号分隔）
        String sqlResponse = sql.getContent().toString();

        // 使用分隔符拆分多个 SQL 查询

        // 返回拆分后的第一个 SQL 查询
        return sqlResponse.split(";\\s*");  // 返回第一个 SQL 查询
    }




    /**
     * 执行查询活动的sql语句（语句末尾不能有分号）
     * @param sql
     * @return
     */
    public List<Activity> executeActivitySQL(String sql) {
        if (!isSafeSQL(sql)) {
            throw new IllegalArgumentException("SQL 不安全，拒绝执行！");
        }

        return entityManager.createNativeQuery(sql, Activity.class).getResultList();
    }

    /**
     * 执行查询帖子的sql语句（语句末尾不能有分号）
     * @param sql
     * @return
     */
    public List<Post> executePostSQL(String sql) {
        if (!isSafeSQL(sql)) {
            throw new IllegalArgumentException("SQL 不安全，拒绝执行！");
        }
        return entityManager.createNativeQuery(sql, Post.class).getResultList();
    }

    /**
     * 校验 SQL 安全性
     * @param sql SQL 字符串
     * @return true 如果 SQL 安全
     */
    private boolean isSafeSQL(String sql) {
        String lowerCaseSQL = sql.toLowerCase();
        return lowerCaseSQL.startsWith("select") &&
                !lowerCaseSQL.contains("drop") &&
                !lowerCaseSQL.contains("delete") &&
                !lowerCaseSQL.contains("insert") &&
                !lowerCaseSQL.contains("update") &&
                !lowerCaseSQL.contains(";");
    }





    /**
     * 非流式请求，目前没啥用放着吃灰
     * @param request
     * @param historyMessageId
     * @return
     */
    public ChatResponse chat (ChatRequest request, String historyMessageId) {
        String input = request.input();
        var userMessage = ChatMessage.builder().role(ChatMessageRole.USER).content(input).build();
//        if (input.matches(".*活动.*")) {
//            String sql= inputParse(input,"活动",ACTIVITY_TABLE_SCHEMA);
//            List<Activity> activities = executeSQL(sql);
//            String activitiesString = activities.toString();
//            userMessage.setContent(input+"+前面是用户提问的问题，以下是APP系统数据库当中的相关数据，请根据用户的问题结合以下数据进行回答："+activitiesString);
//        }
        List<ChatMessage> messages;

        ChatHistory chatHistory = historyMessageId != null ?
                chatHistoryFactory.createMessageWindowChatHistory(historyMessageId): null;

        if (chatHistory != null) {
            chatHistory.add(userMessage);
            messages = chatHistory.getMessages();
            logger.info("Add message \"{}\" to History", userMessage.getContent());
        }
        else {
            messages = List.of(userMessage);
            logger.info("Chat history is null");
        }

//        var prompt = new Prompt(messages);
//        var chatResponse = chatClient.call(prompt);
//        var outputMessage = chatResponse.getResult().getOutput();

        ChatMessage outputMessage = aiServiceDB.doRequest(messages);
        Object outputMessageContent = outputMessage.getContent();

        if (chatHistory != null) {
            chatHistory.add(outputMessage);
            logger.info("Add output messages, total Message: {}", chatHistory.getMessages().size());
        }

        return new ChatResponse(outputMessageContent.toString());
    }

}
