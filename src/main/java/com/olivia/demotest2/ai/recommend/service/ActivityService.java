//package com.olivia.demotest2.ai.recommend.service;
//
//import com.olivia.demotest2.Activity;
//import com.olivia.demotest2.repository.ActivityRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//@Service
//public class ActivityService {
//
//    @Autowired
//    private ActivityRepository activityRepository;
//
//    public Activity createActivity(String title, String description, String location, String time) {
//        Activity activity = new Activity();
//        activity.setTitle(title);
//        activity.setDescription(description);
//        activity.setLocation(location);
//        return activityRepository.save(activity);
//    }
//}
