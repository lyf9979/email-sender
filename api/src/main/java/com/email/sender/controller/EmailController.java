package com.email.sender.controller;

import com.email.sender.service.EmailVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
@RequestMapping("/email")
public class EmailController {
    @Autowired
    private EmailVerificationService verificationService;

    @PostMapping("/sendCode")
    public String sendVerificationCode(@RequestParam String username) {
        verificationService.sendVerificationCode(username);
        Locale locale = LocaleContextHolder.getLocale();
        return "sucess";
    }
}
