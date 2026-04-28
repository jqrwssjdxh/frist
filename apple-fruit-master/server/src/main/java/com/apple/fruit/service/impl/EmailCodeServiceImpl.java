package com.apple.fruit.service.impl;

import com.apple.fruit.service.EmailCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class EmailCodeServiceImpl implements EmailCodeService {

    private static final long CODE_EXPIRE_MS = 5 * 60 * 1000;

    private final ConcurrentHashMap<String, CodeEntry> codeStore = new ConcurrentHashMap<>();

    @Autowired
    private JavaMailSender mailSender;

    private static class CodeEntry {
        String code;
        long expireTime;

        CodeEntry(String code, long expireTime) {
            this.code = code;
            this.expireTime = expireTime;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
    }

    @Override
    public boolean sendCode(String email) {
        String code = generateCode();
        long expireTime = System.currentTimeMillis() + CODE_EXPIRE_MS;
        codeStore.put(email, new CodeEntry(code, expireTime));

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("2159073748@qq.com");
            message.setTo(email);
            message.setSubject("Apple Fruit - 邮箱验证码");
            message.setText("您的验证码为：" + code + "\n验证码有效期为5分钟，请勿泄露给他人。\n\n如非本人操作，请忽略此邮件。");
            mailSender.send(message);
            log.info("验证码已发送到邮箱: {}", email);
        } catch (Exception e) {
            log.error("邮件发送失败: {}", e.getMessage(), e);
            throw new RuntimeException("邮件发送失败，请稍后重试");
        }

        return true;
    }

    @Override
    public boolean checkCode(String email, String code) {
        CodeEntry entry = codeStore.get(email);
        if (entry == null) {
            return false;
        }
        if (entry.isExpired()) {
            codeStore.remove(email);
            return false;
        }
        return entry.code.equals(code);
    }

    @Override
    public boolean verifyCode(String email, String code) {
        CodeEntry entry = codeStore.get(email);
        if (entry == null) {
            return false;
        }
        if (entry.isExpired()) {
            codeStore.remove(email);
            return false;
        }
        boolean valid = entry.code.equals(code);
        if (valid) {
            codeStore.remove(email);
        }
        return valid;
    }

    private String generateCode() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
