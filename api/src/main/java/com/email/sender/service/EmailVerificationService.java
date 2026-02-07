package com.email.sender.service;

import com.mysql.cj.util.StringUtils;
import jakarta.mail.MessagingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Locale;
import java.util.Random;

@Slf4j
public class EmailVerificationService {

    @Autowired
    private EmailService emailService;

    @Autowired
    private TemplateEngine templateEngine;

    public void sendVerificationCode(String username) {

        Locale locale = LocaleContextHolder.getLocale();
        //TODO 改为查询数据库之后要给那个用户发送邮件
        String email = "lyf997942321@gmail.com";
        validateEmail(email);
        // 生成6位随机验证码
        String code = generateVerificationCode(6);
        // 创建邮件
        if (locale.getLanguage().equals("zh")) {
            //TODO 改为模板邮件标题以及内容主题
            String displayName = "管理端验证码";
            //TODO 改为模板邮件标题以及内容主题
            String subject = "密码重置验证码";
            //生成thymeleaf 验证码邮件
            //TODO 改为真实用户昵称
            String nickName = "用户昵称";
            String s = renderEmailTemplate(code, nickName, locale);
            try {
                emailService.sendMail(displayName, email, s, subject);
            } catch (MessagingException e) {
                log.error("发送邮件失败", e);
                throw new RuntimeException("email.sendFail");
            }
        }else {
            String displayName = "RVM Management System Verification Code";
            String subject = "Password reset verification code";
            //生成thymeleaf 验证码邮件
            //TODO 改为真实用户昵称
            String nickName = "用户昵称";
            String s = renderEmailTemplate(code, nickName, locale);
            try {
                emailService.sendMail(displayName, email, s, subject);
            } catch (MessagingException e) {
                log.error("发送邮件失败", e);
                //TODO 改为业务异常
                throw new RuntimeException("email.sendFail");
            }
        }
//        redisTemplate.opsForValue().set(ChangePasswordKey.VERIFICATION_CODE_KEY.getKey() +email,code,5, TimeUnit.MINUTES);
    }

    private static void validateEmail(String email) {
        if (StringUtils.isNullOrEmpty(email)){
            //TODO 改为业务层异常
            throw new RuntimeException("email.empty");
        }else {
            boolean matches = email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
            if (!matches){
                throw new RuntimeException("common.email.formatError");
            }
        }
    }

    /**
     * 生成随机验证码
     */
    private String generateVerificationCode(int length) {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < length; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    private String renderEmailTemplate(String code, String userName,Locale  locale) {
        Context context = new Context();
        context.setVariable("verificationCode", code);
        context.setVariable("username", userName != null ? userName : "尊敬的用户");
        context.setVariable("expirationMinutes", "5");
        context.setVariable("siteName", "RVM Management System");

        // 渲染模板，返回HTML字符串
        if (locale.getLanguage().equals("zh")) {
            return templateEngine.process("email", context);
        }else {
            return templateEngine.process("email-en", context);
        }
    }
}
