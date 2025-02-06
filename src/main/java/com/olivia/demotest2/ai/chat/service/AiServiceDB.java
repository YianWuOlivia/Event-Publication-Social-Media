package com.olivia.demotest2.ai.chat.service;


import com.olivia.demotest2.ai.chat.common.ErrorCode;
import com.olivia.demotest2.ai.chat.exception.BusinessException;
import com.volcengine.ark.runtime.model.completion.chat.*;
import com.volcengine.ark.runtime.service.ArkService;
import io.reactivex.Flowable;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 通用AI调用能力  
 */  
@Component
public class AiServiceDB {

    @Resource
    private ArkService service;

    private String ENDPOINT_ID="ep-20250108143344-skf9h";

    /**
     * 通用请求    用于封装
     * @param messages
     * @return
     */
    public ChatMessage doRequest(List<ChatMessage> messages){
        //构建请求
        //请求id可以自己创建，也可以自动生成，类比数据库主键
        //String requestId = String.format(requestIdTemplate, System.currentTimeMillis());
        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                .model(ENDPOINT_ID)
                //false代表回答全部生成才返回，true代表生成一个字返回一个字
                .messages(messages)
                .build();
        try{
            ChatCompletionResult chatCompletion = service.createChatCompletion(chatCompletionRequest);
            return chatCompletion.getChoices().get(0).getMessage();
        }catch (Exception e){
            e.printStackTrace();
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,e.getMessage());
        }
    }

    /**
     * 通用请求（简化消息传递）     用于封装
     * @param systemMessage
     * @param userMessage
     * @return
     */
    public ChatMessage doRequest(String systemMessage,String userMessage){
        List<ChatMessage> chatMessageList = new ArrayList<>();
        ChatMessage systemChatMessage = ChatMessage.builder().role(ChatMessageRole.SYSTEM).content(systemMessage).build();
        chatMessageList.add(systemChatMessage);
        ChatMessage userChatMessage = ChatMessage.builder().role(ChatMessageRole.USER).content(userMessage).build();
        chatMessageList.add(userChatMessage);
        return doRequest(chatMessageList);
    }

    /**
     * 同步请求             用于封装
     * @param systemMessage
     * @param userMessage
     * @param temperature
     * @return
     */
    public ChatMessage doSyncRequest(String systemMessage,String userMessage,Float temperature){
        return doRequest(systemMessage,userMessage);
    }





    /**
     * 通用流式请求           用于封装
     * @param messages
     * @return
     */
    public Flowable<ChatCompletionChunk> doStreamRequest(List<ChatMessage> messages){
        //构建请求
        ChatCompletionRequest streamChateCompletionRequest=ChatCompletionRequest.builder()
                .model(ENDPOINT_ID)
                .messages(messages)
                .build();
        try{
            Flowable<ChatCompletionChunk> chatCompletionChunkFlowable = service.streamChatCompletion(streamChateCompletionRequest);
            return chatCompletionChunkFlowable;
        }catch (Exception e){
            e.printStackTrace();
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,e.getMessage());
        }
    }


    /**
     * 通用流式请求（简化消息传递）          用于封装
     * @param systemMessage
     * @param userMessage
     * @return
     */
    public Flowable<ChatCompletionChunk> doStreamRequest(String systemMessage,String userMessage){
        List<ChatMessage> chatMessageList = new ArrayList<>();
        ChatMessage systemChatMessage = ChatMessage.builder().role(ChatMessageRole.SYSTEM).content(systemMessage).build();
        chatMessageList.add(systemChatMessage);
        ChatMessage userChatMessage = ChatMessage.builder().role(ChatMessageRole.USER).content(userMessage).build();
        chatMessageList.add(userChatMessage);
        return doStreamRequest(chatMessageList);
    }









}