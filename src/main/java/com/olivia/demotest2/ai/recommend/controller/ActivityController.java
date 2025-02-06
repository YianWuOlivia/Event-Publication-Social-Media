//package com.olivia.demotest2.ai.recommend.controller;
//
//import com.olivia.demotest2.Activity;
//import com.olivia.demotest2.ai.recommend.service.ActivityService;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.MediaType;
//import org.springframework.web.bind.annotation.*;
//import java.io.IOException;
//import java.util.concurrent.BlockingQueue;
//import java.util.concurrent.LinkedBlockingQueue;
//
//@RestController
//@RequestMapping("/activities")
//public class ActivityController {
//
//    private final ActivityService activityService;
//
//    // 用于存储推送给客户端的活动数据
//    private final BlockingQueue<Activity> activityQueue = new LinkedBlockingQueue<>();
//
//    @Autowired
//    public ActivityController(ActivityService activityService) {
//        this.activityService = activityService;
//    }
//
//    // 推送活动数据的 SSE 接口
//    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
//    public void streamActivities(HttpServletResponse response) throws IOException {
//        response.setContentType("text/event-stream");
//        response.setCharacterEncoding("UTF-8");
//
//        while (true) {
//            try {
//                // 阻塞直到队列中有新活动
//                Activity activity = activityQueue.take();
//                // 发送活动数据给客户端
//                response.getWriter().write("data: " + activityToJson(activity) + "\n\n");
//                response.getWriter().flush();
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    // 创建新活动并推送
//    @PostMapping
//    public Activity createActivity(@RequestParam String title, @RequestParam String description,
//                                   @RequestParam String location, @RequestParam String time) {
//        Activity activity = activityService.createActivity(title, description, location, time);
//        try {
//            // 活动发布后，将活动数据放入队列，等待 SSE 推送
//            activityQueue.put(activity);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//        return activity;
//    }
//
//    // 将活动转换为 JSON 格式
//    private String activityToJson(Activity activity) {
//        return String.format("{\"id\": %d, \"title\": \"%s\", \"description\": \"%s\", \"location\": \"%s\"}",
//                activity.getId(), activity.getTitle(), activity.getDescription(), activity.getLocation());
//    }
//}
