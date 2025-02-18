package com.olivia.demotest2.response;

import lombok.Data;

/**
 * @author guozhengming
 * TODO
 * @date 2025/2/17 19:27
 */
@Data
public class SystemMessage {

    //用户名或者活动名
    private String name;

    //图片地址
    private String imageUrl;

    //文案
    private String content;
}
