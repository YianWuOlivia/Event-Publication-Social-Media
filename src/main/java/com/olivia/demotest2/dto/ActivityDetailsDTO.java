package com.olivia.demotest2.dto;

import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.entity.User;

import java.util.List;

public class ActivityDetailsDTO {
    private Activity activity;
    private User creator;
    private int remainingspots;
    private List<User> recentRegistrants;
    private Double distance; // Optional field to store distance


    public ActivityDetailsDTO(Activity activity, User creator, int remainingspots, List<User> recentRegistrants) {
        this.activity = activity;
        this.creator = creator;
        this.remainingspots = remainingspots;
        this.recentRegistrants = recentRegistrants;
    }

    public ActivityDetailsDTO(Activity activity, User creator, int remainingspots, List<User> recentRegistrants, Double distance) {
        this.activity = activity;
        this.creator = creator;
        this.remainingspots = remainingspots;
        this.recentRegistrants = recentRegistrants;
        this.distance = distance;
    }

    public ActivityDetailsDTO(Activity activity, int remainingspots, Double distance) {
        this.activity = activity;
        this.remainingspots = remainingspots;
        this.distance = distance;
    }

    public Activity getActivity() {
        return activity;
    }

    public User getCreator() {
        return creator;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public int getRemainingspots() {
        return remainingspots;
    }

    public void setRemainingspots(int remainingspots) {
        this.remainingspots = remainingspots;
    }

    public List<User> getRecentRegistrants() {
        return recentRegistrants;
    }

    public void setRecentRegistrants(List<User> recentRegistrants) {
        this.recentRegistrants = recentRegistrants;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }
}
