package com.email.sender.service;
import com.email.sender.config.EmailConfig;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
public class EmailService {


    @Autowired
    private EmailConfig emailConfig;

    @Autowired
    private JavaMailSender mailSender;


    /**
     * 发送邮件
     * @param displayName 发送方别名
     * @param to 接收方
     * @param content 邮件内容
     * @param subject 邮件主题
     * @param in  附件
     */
    public void sendMail(String displayName , String to , String content, String subject, ByteArrayResource in) throws MessagingException {
        doSendMail(displayName, to, content, subject,in);
    }


    /**
     * 发送邮件
     * @param displayName 发送方别名
     * @param to 接收方
     * @param content 邮件内容
     * @param subject 邮件主题
     */
    public void sendMail(String displayName , String to ,String content, String subject) throws MessagingException{
            doSendMail(displayName, to, content, subject,null);
    }

    /**
     * 发送邮件
     * @param displayName 发送方别名
     * @param to 接收方
     * @param content 邮件内容
     * @param subject 邮件主题
     */
    private void doSendMail(String displayName, String to, String content, String subject, ByteArrayResource in) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        //设置邮件内容
        messageHelper.setFrom(displayName +"<"+emailConfig.getUsername()+">");
        messageHelper.setTo(to);
        messageHelper.setSubject(subject);
        if (in!=null){
            messageHelper.addAttachment("附件",in);
        }
        //生成thymeleaf 验证码邮件
        messageHelper.setText(content,true);
        mailSender.send(mimeMessage);
    }
}
