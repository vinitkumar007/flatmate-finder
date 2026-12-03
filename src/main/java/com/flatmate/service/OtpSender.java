package com.flatmate.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OtpSender {

    private static final Logger log = LoggerFactory.getLogger(OtpSender.class);

    @Value("${app.dev-mode:true}")
    private boolean devMode;

    public void send(String email, String otp) {
        if (devMode) {
            log.info("[DEV MODE] {} ka OTP = {}", email, otp);
        }
        // Asli app me yahan email ya SMS bhejne ka code aayega.
        // OTP ko kabhi log me print mat karo (sirf dev mode me).
    }
}