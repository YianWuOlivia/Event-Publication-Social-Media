package com.olivia.demotest2.dto;

import com.olivia.demotest2.entity.Activity;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "活动及用户互动状态DTO")
public class ActivityWithStatusDTO {
    private boolean isCollected;
    private boolean isRegistered;
    private boolean isCancelled_Register;
    private Activity activity;

    public ActivityWithStatusDTO(Activity activity, boolean isCollected, boolean isRegistered, boolean isCancelled_Register) {
        this.activity = activity;
        this.isCollected = isCollected;
        this.isRegistered = isRegistered;
        this.isCancelled_Register = isCancelled_Register;
    }

    public boolean isCollected() {
        return isCollected;
    }

    public void setCollected(boolean collected) {
        isCollected = collected;
    }

    public boolean isRegistered() {
        return isRegistered;
    }

    public boolean isCancelled_Register() {
        return isCancelled_Register;
    }

    public void setCancelled_Register(boolean cancelled_Register) {
        isCancelled_Register = cancelled_Register;
    }

    public void setRegistered(boolean registered) {
        isRegistered = registered;
    }

    public Activity getActivity() {
        return activity;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }
}
