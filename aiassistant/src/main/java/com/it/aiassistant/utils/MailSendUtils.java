package com.it.aiassistant.utils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;



/**
 * 邮件发送工具类
 */
@Component
public class MailSendUtils {

    // 注入Spring自动配置的JavaMailSender
    @Autowired
    private JavaMailSender javaMailSender;

    // 发送者邮箱（从配置文件中读取，与application.yml中的username一致）
    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * 发送简单文本邮件
     * @param toEmail 接收者邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     */
    public void sendSimpleTextMail(String toEmail, String subject, String content) {
        // 构建简单邮件消息
        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setFrom(fromEmail); // 发送者
        simpleMailMessage.setTo(toEmail); // 接收者（可传入多个String，支持多人发送）
        simpleMailMessage.setSubject(subject); // 邮件主题
        simpleMailMessage.setText(content); // 邮件内容

        // 发送邮件
        javaMailSender.send(simpleMailMessage);
    }

    /**
     * 发送HTML格式邮件（支持更丰富的样式，如表格、颜色等）
     * @param toEmail 接收者邮箱
     * @param subject 邮件主题
     * @param htmlContent HTML格式的邮件内容
     * @throws MessagingException 邮件发送异常
     */
    public void sendHtmlMail(String toEmail, String subject, String htmlContent) throws MessagingException, MessagingException {
        // 构建复杂邮件消息（支持HTML、附件等）
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        // MimeMessageHelper：简化复杂邮件构建，true表示支持多部分（HTML/附件等）
        MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        mimeMessageHelper.setFrom(fromEmail);
        mimeMessageHelper.setTo(toEmail);
        mimeMessageHelper.setSubject(subject);
        // 第二个参数true：表示邮件内容是HTML格式
        mimeMessageHelper.setText(htmlContent, true);

        // 发送邮件
        javaMailSender.send(mimeMessage);
    }
}