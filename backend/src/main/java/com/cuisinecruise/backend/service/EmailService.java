package com.cuisinecruise.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String posiljalac;
    private final String adresaAplikacije;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String posiljalac,
            @Value("${app.frontend-url}") String adresaAplikacije) {

        this.mailSender = mailSender;
        this.posiljalac = posiljalac;
        this.adresaAplikacije = adresaAplikacije;
    }

    public void posaljiAktivacioniEmail(String email, String token) {
        if (posiljalac.isBlank()) {
            throw new MailSendException("Adresa posiljaoca nije podesena.");
        }

        String link = adresaAplikacije + "/activate#" + token;

        SimpleMailMessage poruka = new SimpleMailMessage();
        poruka.setFrom(posiljalac);
        poruka.setTo(email);
        poruka.setSubject("Activate your CuisineCruise account");
        poruka.setText("""
                Welcome to CuisineCruise!

                Open this link and confirm your email address to activate your account:
                %s

                The link expires in 24 hours.
                If you did not create this account, you can ignore this email.
                """.formatted(link));

        mailSender.send(poruka);
    }

    public void posaljiEmailZaResetovanjeLozinke(String email, String token) {
        if (posiljalac.isBlank()) {
            throw new MailSendException("Adresa posiljaoca nije podesena.");
        }

        String link = adresaAplikacije + "/reset-password#" + token;
        SimpleMailMessage poruka = new SimpleMailMessage();
        poruka.setFrom(posiljalac);
        poruka.setTo(email);
        poruka.setSubject("Reset your CuisineCruise password");
        poruka.setText("""
                Open this link to choose a new password for your CuisineCruise account:
                %s

                The link expires in 30 minutes and can only be used once.
                If you did not request a password reset, you can ignore this email.
                """.formatted(link));

        mailSender.send(poruka);
    }
}
