package com.apple.fruit.service;

public interface EmailCodeService {

    boolean sendCode(String email);

    boolean checkCode(String email, String code);

    boolean verifyCode(String email, String code);
}
