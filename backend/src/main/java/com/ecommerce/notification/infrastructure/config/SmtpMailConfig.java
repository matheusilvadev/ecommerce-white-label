package com.ecommerce.notification.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

/**
 * Cria o JavaMailSender com auth e STARTTLS desativados automaticamente
 * quando MAIL_HOST for localhost/127.0.0.1 ou MAIL_USERNAME estiver vazio.
 * Para SMTPs externos (produção) as propriedades do application.yml são
 * respeitadas normalmente.
 */
@Configuration
@ConditionalOnExpression("'${spring.mail.host:}'.length() > 0")
public class SmtpMailConfig {

    @Value("${spring.mail.host:}")
    private String host;

    @Value("${spring.mail.port:587}")
    private int port;

    @Value("${spring.mail.username:}")
    private String username;

    @Value("${spring.mail.password:}")
    private String password;

    @Value("${spring.mail.properties.mail.smtp.auth:true}")
    private String smtpAuth;

    @Value("${spring.mail.properties.mail.smtp.starttls.enable:true}")
    private String smtpStarttls;

    @Bean
    @Primary
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(host);
        sender.setPort(port);
        sender.setUsername(username);
        sender.setPassword(password);

        boolean disableAuth = "localhost".equals(host) || "127.0.0.1".equals(host)
                              || username == null || username.isBlank();

        Properties props = new Properties();
        props.put("mail.smtp.auth",           disableAuth ? "false" : smtpAuth);
        props.put("mail.smtp.starttls.enable", disableAuth ? "false" : smtpStarttls);

        sender.setJavaMailProperties(props);
        return sender;
    }
}
