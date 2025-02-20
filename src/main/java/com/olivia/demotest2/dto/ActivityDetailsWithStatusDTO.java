package com.olivia.demotest2.dto;

import com.olivia.demotest2.dto.ActivityDetailsDTO;

public class ActivityDetailsWithStatusDTO {
        private boolean isCollected;
        private boolean isRegistered;
        private boolean isCancelled_Register;
        private ActivityDetailsDTO activityDetails;


        // Constructor
        public ActivityDetailsWithStatusDTO(ActivityDetailsDTO activityDetails, boolean isCollected, boolean isRegistered) {
            this.activityDetails = activityDetails;
            this.isCollected = isCollected;
            this.isRegistered = isRegistered;
        }
    public ActivityDetailsWithStatusDTO(ActivityDetailsDTO activityDetails,boolean isCollected, boolean isRegistered,boolean isCancelled_Register ) {
            this.isCollected = isCollected;
            this.isRegistered = isRegistered;
            this.isCancelled_Register = isCancelled_Register;
    }

        //
        // Getters and Setters
        public boolean isCollected() {
            return isCollected;
        }

        public void setCollected(boolean isCollected) {
            this.isCollected = isCollected;
        }

        public boolean isRegistered() {
            return isRegistered;
        }

        public void setRegistered(boolean isRegistered) {
            this.isRegistered = isRegistered;
        }

    public ActivityDetailsDTO getActivityDetails() {
        return activityDetails;
    }
    public void setActivityDetails(ActivityDetailsDTO activityDetails) {
            this.activityDetails = activityDetails;
    }

    public boolean isCancelled_Register() {
        return isCancelled_Register;
    }

    public void setCancelled_Register(boolean cancelled_Register) {
        isCancelled_Register = cancelled_Register;
    }
}
