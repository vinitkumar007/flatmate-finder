package com.flatmate.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class OtpSender {

    private static final Logger log = LoggerFactory.getLogger(OtpSender.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final boolean devMode;
    private final String mailHost;
    private final String from;

    public OtpSender(ObjectProvider<JavaMailSender> mailSender,
                     @Value("${app.dev-mode:true}") boolean devMode,
                     @Value("${spring.mail.host:}") String mailHost,
                     @Value("${app.mail.from:}") String from) {
        this.mailSender = mailSender;
        this.devMode = devMode;
        this.mailHost = mailHost;
        this.from = from;
    }

    @Async
    public void send(String email, String otp) {
        if (devMode) {
            log.info("[DEV MODE] {} ka OTP = {}", email, otp);
        }

        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null || mailHost.isBlank() || from.isBlank()) {
            return;
        }

        try {
            SimpleMailMessage m = new SimpleMailMessage();
            m.setFrom(from);
            m.setTo(email);
            m.setSubject("FlatMate Finder: aapka OTP");
            m.setText("Aapka OTP: " + otp + "\n\nYe 10 minute tak chalega. Isse kisi ko mat batana.");
            sender.send(m);
        } catch (MailException e) {
            log.error("OTP email nahi gaya: {}", e.getClass().getSimpleName());
        }
    }
}