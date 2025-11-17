package org.example.newsweb.service;

import org.example.newsweb.entity.User;
import org.example.newsweb.vo.UserVO;


public interface UserService {
    public User getUserById(Long id);

    User getPasswordByEmail(String account);

    void insertUser(User user);

    User findByUserEmail(String email);

    User getByEmail(String account);

    Boolean update(UserVO userVO);
}
