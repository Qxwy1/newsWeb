package org.example.newsweb.service;

import org.example.newsweb.entity.UserLikes;

public interface NewsLikeService {
    Boolean getLikeOrNolike(UserLikes userLikes);
}
