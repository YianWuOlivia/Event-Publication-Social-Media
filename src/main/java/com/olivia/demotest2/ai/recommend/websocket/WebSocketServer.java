//package com.olivia.demotest2.ai.recommend.websocket;
//
//import com.alibaba.fastjson.JSONObject;
//import com.olivia.demotest2.ai.recommend.entity.Activity;
//import com.olivia.demotest2.ai.recommend.repository.ActivityRepository;
//import com.werun.common.utils.UserUtils;
//import com.werun.system.entity.Message;
//import com.werun.system.repository.MessageRepository;
//import jakarta.websocket.*;
//import jakarta.websocket.server.PathParam;
//import jakarta.websocket.server.ServerEndpoint;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang.StringUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//import java.io.IOException;
//import java.time.Instant;
//import java.util.concurrent.ConcurrentHashMap;
//
//@Slf4j
//@ServerEndpoint(value = "/websocket/server/{userId}")
//@Component
//public class WebSocketServer {
//    //记录在线连接数
//    private static int onlineCount = 0;
//    //记录用户与EndPoint的映射
//    private static ConcurrentHashMap<String, WebSocketServer> webSocketMap=new ConcurrentHashMap<>();
//
//    private Session session;
//    private Long userId;
//
//    private long lastHeartbeatTime;
//
//    private static final long HEARTBEAT_TIMEOUT=30*1000;
//
//
//    private static ActivityRepository activityRepository;
//    @Autowired
//    public static void setMessageRepository(ActivityRepository activityRepository) {
//        WebSocketServer.activityRepository = activityRepository;
//    }
//
//    @OnOpen
//    public void onOpen(Session session) {
//        this.session=session;
//        this.lastHeartbeatTime=System.currentTimeMillis();
//        this.userId= UserUtils.getUserId();
//        webSocketMap.put(userId.toString(),this);
//        String key = userId + "";
//        //判断该用户的连接是否已经存在，若已经建立连接则将旧链接删除，将新连接加入
//        if (webSocketMap.containsKey(key)) {
//            webSocketMap.put(key, this);
//        } else {
//            //加入set中
//            webSocketMap.put(key, this);
//            //在线数加1
//            addOnlineCount();
//        }
//        log.info("用户连接:" + userId + ",当前在线人数为:" + getOnlineCount());
//        //找到属于当前用户的未推送的消息，然后遍历开始推送
//        for (Activity activity : activityRepository.queryAllByIsPushedAndReceiverId(userId)) {
//            //发送成功，则更新数据库
//            if(sendMessage(activity, userId)){
//                activityRepository.save(activity);
//            }
//        }
//        try {
//            session.getBasicRemote().sendText("连接成功");
//        } catch (IOException e) {
//            log.error("用户:{}网络异常!", userId);
//        }
//    }
//    @OnMessage
//    public void onMessage(String message,Session session) {
//        if(!message.isEmpty()){
//            JSONObject jsonObject=JSONObject.parseObject(message);
//            if(jsonObject.containsKey("type")){
//                String type=jsonObject.getString("type");
//                if("heartbeat".equals(type)){
//                    this.lastHeartbeatTime=System.currentTimeMillis();
//                }
//                jsonObject.put("heartbeat", "success");
//                jsonObject.put("sendType", "callback");
//                if(userId!=null&&webSocketMap.containsKey(userId.toString()))
//                    webSocketMap.get(userId.toString()).sendObject(jsonObject);
//                else
//                    log.error("收到心跳包，但此时用户{}不在线", userId);
//            }
//        }
//    }
//    @OnError
//    public void onError(Throwable error) {
//        log.error("用户连接错误:{},原因:{}", userId, error.getMessage());
//        error.printStackTrace();
//    }
//    @OnClose
//    public void onClose(@PathParam("userId") Long userId) {
//        String key=userId+"";
//        if(webSocketMap.containsKey(key)){
//            webSocketMap.remove(key);
//            subOnlineCount();
//        }
//        log.info("用户{}退出,当前在线人数为{}", userId, getOnlineCount());
//    }
//
//    @Scheduled(fixedDelay = 10000)//每隔10秒检查一次心跳
//    private static void checkHeartbeat(){
//        System.out.println("开始检测心跳");
//        long currentTime=System.currentTimeMillis();
//        webSocketMap.forEach((key,value)->{
//            if (currentTime-value.lastHeartbeatTime>HEARTBEAT_TIMEOUT){
//                log.error("用户{}心跳超时",value.userId);
//                //value.onClose(value.userId);
//                webSocketMap.remove(key);
//                subOnlineCount();
//                log.info("用户{}退出,当前在线人数为{}", key, getOnlineCount());
//            }
//        });
//
//    }
//
//    public static boolean sendMessage(Activity activity,Long userId) {
//        String key=userId+"";
//        if(userId!=null&&webSocketMap.containsKey(key)){
//            webSocketMap.get(key).sendObject(activity);
//            return true;
//        }else {
//            log.error("用户{}不在线",userId);
//            return false;
//        }
//
//    }
//    public void sendObject(Object object){
//        try {
//            this.session.getBasicRemote().sendObject(object);
//        } catch (EncodeException | IOException e) {
//            //throw new RuntimeException(e);
//            e.printStackTrace();
//        }
//    }
//
//    public static synchronized int getOnlineCount() {
//        return onlineCount;
//    }
//
//    public static synchronized void addOnlineCount() {
//        WebSocketServer.onlineCount++;
//    }
//
//    public static synchronized void subOnlineCount() {
//        WebSocketServer.onlineCount--;
//    }
//}
