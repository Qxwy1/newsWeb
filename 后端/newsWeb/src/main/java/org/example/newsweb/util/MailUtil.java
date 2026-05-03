package org.example.newsweb.util;

import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class MailUtil {
    @Resource
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.from}")
    private String from;

    public String getMailCode(String account){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(account);
        message.setSubject("主题：注册验证码");

        Random random = new Random();
        int randomNum = random.nextInt(1000000);
        String randomCode = String.format("%06d",randomNum);
        System.out.print("验证码:"+randomNum);
        message.setText("你好，小万新闻网站登录验证码："+randomCode + "，五分钟有效");
        javaMailSender.send(message);
        return randomCode;
    }
}
