package com.pharmaledger.services;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Sends notifications via Email (SMTP) and Telegram Bot API.
 * Config from classpath: notification.properties (smtp.*, telegram.bot.token).
 */
public class NotificationSendService {

    private static final Logger LOG = Logger.getLogger(NotificationSendService.class.getName());
    private static volatile Properties config;

    private static Properties loadConfig() {
        if (config != null) return config;
        synchronized (NotificationSendService.class) {
            if (config != null) return config;
            config = new Properties();
            try (InputStream in = NotificationSendService.class.getClassLoader()
                    .getResourceAsStream("notification.properties")) {
                if (in != null) config.load(in);
            } catch (IOException e) {
                LOG.log(Level.WARNING, "Could not load notification.properties", e);
            }
            return config;
        }
    }

    /**
     * Send email. Returns true if sent, false if config missing or error.
     */
    public boolean sendEmail(String toEmail, String subject, String body) {
        Properties cfg = loadConfig();
        String host = cfg.getProperty("smtp.host");
        if (host == null || host.trim().isEmpty()) return false;
        String portStr = cfg.getProperty("smtp.port", "587");
        String user = cfg.getProperty("smtp.user");
        String password = cfg.getProperty("smtp.password");
        String from = cfg.getProperty("smtp.from", user);
        boolean tls = "true".equalsIgnoreCase(cfg.getProperty("smtp.tls", "true"));

        try {
            Properties props = new Properties();
            props.put("mail.smtp.host", host);
            props.put("mail.smtp.port", portStr);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", String.valueOf(tls));

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(user, password);
                }
            });
            MimeMessage msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(from));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            msg.setSubject(subject, "UTF-8");
            msg.setText(body, "UTF-8");
            Transport.send(msg);
            LOG.info("Email sent to " + toEmail);
            return true;
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Email send failed to " + toEmail, e);
            return false;
        }
    }

    /**
     * Send Telegram message. channelAddress = chat_id. Returns true if sent.
     */
    public boolean sendTelegram(String chatId, String text) {
        Properties cfg = loadConfig();
        String token = cfg.getProperty("telegram.bot.token");
        if (token == null || token.trim().isEmpty() || chatId == null || chatId.trim().isEmpty())
            return false;

        String urlStr = "https://api.telegram.org/bot" + token + "/sendMessage";
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");

            String form = "chat_id=" + java.net.URLEncoder.encode(chatId, StandardCharsets.UTF_8.name())
                    + "&text=" + java.net.URLEncoder.encode(text, StandardCharsets.UTF_8.name())
                    + "&parse_mode=HTML";
            conn.getOutputStream().write(form.getBytes(StandardCharsets.UTF_8));

            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                LOG.info("Telegram sent to chat " + chatId);
                return true;
            }
            return false;
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Telegram send failed to " + chatId, e);
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}
