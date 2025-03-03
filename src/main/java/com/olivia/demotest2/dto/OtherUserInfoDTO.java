package com.olivia.demotest2.dto;

import com.olivia.demotest2.entity.User;
import lombok.Data;

@Data
public class OtherUserInfoDTO {
    private User user;
    private int followerStatus;//0未关注，1关注，2互关
    private int issuePostCount;
    private int issueActivityCount;
    private int issueVideoCount;
    private int collectPostCount;
    private int collectActivityCount;
    private int collectVideoCount;
}