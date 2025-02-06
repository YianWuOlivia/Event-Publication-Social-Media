package com.olivia.demotest2.ai.chat.service;


import com.olivia.demotest2.ai.chat.common.ErrorCode;
import com.olivia.demotest2.ai.chat.exception.BusinessException;
import com.zhipu.oapi.ClientV4;
import com.zhipu.oapi.Constants;
import com.zhipu.oapi.service.v4.api.KnowledgeClientApiService;
import com.zhipu.oapi.service.v4.file.FileApiResponse;
import com.zhipu.oapi.service.v4.file.UploadFileRequest;
import com.zhipu.oapi.service.v4.knowledge.KnowledgeBaseParams;
import com.zhipu.oapi.service.v4.knowledge.KnowledgeResponse;
import com.zhipu.oapi.service.v4.model.*;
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
public class AiService {

    @Resource
    private ClientV4 clientV4;


    //随机数：默认是0.95，高了就是不稳定，低了就是稳定
    //稳定的随机数
    private static final float STABLE_TEMPERATURE = 0.05f;

    //不稳定的随机数
    private static final float UNSTABLE_TEMPERATURE = 0.99f;


    /**
     * 同步请求（答案较稳定）      封装可用
     * @param messages        历史消息记录
     * @return
     */
    public ChatMessage doSyncStableRequest(List<ChatMessage> messages){
        return doRequest(messages,Boolean.FALSE,STABLE_TEMPERATURE);
    }


    /**
     * 同步请求（答案较不稳定）      封装可用
     * @param systemMessage
     * @param userMessage
     * @return
     */
    public ChatMessage doSyncUnstableRequest(String systemMessage,String userMessage){
        return doRequest(systemMessage,userMessage,Boolean.FALSE,UNSTABLE_TEMPERATURE);
    }



    /**
     * 通用请求    用于封装
     * @param messages
     * @param stream
     * @param temperature
     * @return
     */
    public ChatMessage doRequest(List<ChatMessage> messages, Boolean stream, Float temperature){
        //构建请求
        //请求id可以自己创建，也可以自动生成，类比数据库主键
        //String requestId = String.format(requestIdTemplate, System.currentTimeMillis());
        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                .model(Constants.ModelChatGLM4)
                //false代表回答全部生成才返回，true代表生成一个字返回一个字
                .stream(stream)
                //.temperature(temperature)
                //异步不会立马返回回答，而是返回id，回头要根据id去查询
                //        .invokeMethod(Constants.invokeMethodAsync)
                .messages(messages)
                .invokeMethod(Constants.invokeMethod)
                //        .requestId(requestId)
                .build();
        try{
            ModelApiResponse invokeModelApiResp = clientV4.invokeModelApi(chatCompletionRequest);
            return invokeModelApiResp.getData().getChoices().get(0).getMessage();
        }catch (Exception e){
            e.printStackTrace();
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,e.getMessage());
        }
    }

    /**
     * 通用请求（简化消息传递）     用于封装
     * @param systemMessage
     * @param userMessage
     * @param stream
     * @param temperature
     * @return
     */
    public ChatMessage doRequest(String systemMessage,String userMessage, Boolean stream,Float temperature){
        List<ChatMessage> chatMessageList = new ArrayList<>();
        ChatMessage systemChatMessage = new ChatMessage(ChatMessageRole.SYSTEM.value(), systemMessage);
        chatMessageList.add(systemChatMessage);
        ChatMessage userChatMessage = new ChatMessage(ChatMessageRole.USER.value(),userMessage);
        chatMessageList.add(userChatMessage);
        return doRequest(chatMessageList,stream,temperature);
    }

    /**
     * 同步请求             用于封装
     * @param systemMessage
     * @param userMessage
     * @param temperature
     * @return
     */
    public ChatMessage doSyncRequest(String systemMessage,String userMessage,Float temperature){
        return doRequest(systemMessage,userMessage,Boolean.FALSE,temperature);
    }





    /**
     * 通用流式请求           用于封装
     * @param messages
     * @return
     */
    public Flowable<ModelData> doStreamRequest(List<ChatMessage> messages){
        ArrayList<ChatTool> chatToolList = new ArrayList<>();
        ChatTool chatTool = new ChatTool();
        chatTool.setType(ChatToolType.RETRIEVAL.value());

        // 创建 OkHttpClient 并设置 Authorization 头
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(new Interceptor() {
                    @Override
                    public Response intercept(Interceptor.Chain chain) throws IOException {
                        Request original = chain.request();
                        Request request = original.newBuilder()
                                .header("Authorization", "Bearer " + "26a9d4309544c2c84f9fe38f36437581.EscstRG1IRNlqHn5")
                                .build();
                        return chain.proceed(request);
                    }
                })
                .build();
        KnowledgeClientApiService knowledgeClientApiService = new KnowledgeClientApiService(okHttpClient,Constants.BASE_URL);

        KnowledgeBaseParams knowledgeBaseParams = KnowledgeBaseParams.builder()
                .embeddingId(1)
                .name("寻研共享知识库")
                .build();

        KnowledgeResponse knowledgeResponse = knowledgeClientApiService.knowledgeCreate(knowledgeBaseParams).apply(clientV4);
        String knowledgeId = knowledgeResponse.getData().getId();


        UploadFileRequest request = UploadFileRequest.builder()
                .filePath(Paths.get("D:\\develop\\code(java)\\xunyan\\demotest2\\src\\main\\resources\\demo").toString())
                .purpose("retrieval")
                .build();
        FileApiResponse file = clientV4.invokeUploadFileApi(request);

        Retrieval retrieval = new Retrieval();
        retrieval.setKnowledge_id(knowledgeId);
        chatTool.setRetrieval(retrieval);
        chatToolList.add(chatTool);
        //构建请求
        //请求id可以自己创建，也可以自动生成，类比数据库主键
        //String requestId = String.format(requestIdTemplate, System.currentTimeMillis());
        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                .model(Constants.ModelChatGLM4)
                //false代表回答全部生成才返回，true代表生成一个字返回一个字
                .stream(Boolean.TRUE)
                .temperature(STABLE_TEMPERATURE)
                //异步不会立马返回回答，而是返回id，回头要根据id去查询
                //        .invokeMethod(Constants.invokeMethodAsync)
                .messages(messages)
                .tools(chatToolList)
                .invokeMethod(Constants.invokeMethod)
                //        .requestId(requestId)
                .build();
        try{
            ModelApiResponse invokeModelApiResp = clientV4.invokeModelApi(chatCompletionRequest);
            return invokeModelApiResp.getFlowable();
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
    public Flowable<ModelData> doStreamRequest(String systemMessage,String userMessage){
        List<ChatMessage> chatMessageList = new ArrayList<>();
        ChatMessage systemChatMessage = new ChatMessage(ChatMessageRole.SYSTEM.value(), systemMessage);
        chatMessageList.add(systemChatMessage);
        ChatMessage userChatMessage = new ChatMessage(ChatMessageRole.USER.value(),userMessage);
        chatMessageList.add(userChatMessage);
        return doStreamRequest(chatMessageList);
    }









}