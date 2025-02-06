package com.olivia.demotest2.dto;

import com.olivia.demotest2.entity.Post;
import com.olivia.demotest2.entity.User;

public class PostWithUserDTO {
    private Post post;
    private User user;

    public PostWithUserDTO(Post post, User user) {
        this.post = post;
        this.user = user;
    }

    // Getters and Setters
    public Post getPost() {
        return post;
    }

    public void setPost(Post post) {
        this.post = post;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
