package com.trading.service.implementation;

import com.trading.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class EmailServiceImplementation implements EmailService {

    private JavaMailSender javaMailSender;
    @Override
    public void sendOtp(String email, String otp) throws MessagingException {

        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");

        String subject = "Verify OTP";

        String text = "Your verification code is: " + otp;

        helper.setSubject(subject);
        helper.setText(text);
        helper.setTo(email);

        try {
            javaMailSender.send(mimeMessage);
        } catch (MailException e) {
            throw new MessagingException("Error while sending email");
        }

    }
}
