package org.example.newsweb.service.ServeImpl;

import jakarta.annotation.Resource;
import org.example.newsweb.entity.User;
import org.example.newsweb.mapper.UserMapper;
import org.example.newsweb.service.UserService;
import org.example.newsweb.util.Md5Util;
import org.example.newsweb.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Resource
    private UserMapper userMapper;

    /**
     * 根据id查询用户
     * @param id
     * @return
     */
    @Override
    public User getUserById(Long id) {
        User user=userMapper.getUserById(id);
        return user;
    }

    /**
     * 根据账户查询密码
     * @param account
     * @return
     */
    @Override
    public User getPasswordByEmail(String account) {
        return userMapper.getPasswordByEmail(account);
    }

    /**
     * 用户注册
     * @param user
     */
    @Override
    public void insertUser(User user) {
        //对密码加密
        user.setPassword(Md5Util.getMD5String(user.getPassword()));
        userMapper.insertUser(user);
    }

    /**
     * 根据账号查询用户信息
     * @param email
     * @return
     */
    @Override
    public User findByUserEmail(String email) {
        return userMapper.findByUserEmail(email);
    }

    @Override
    public User getByEmail(String email) {
        return userMapper.getByEmail(email);
    }

    /**
     * 更新用户信息
     * @param userVO
     * @return
     */
    @Override
    public Boolean update(UserVO userVO) {
        User user = new User();
        BeanUtils.copyProperties(userVO,user);
        return userMapper.update(user);
    }
}
