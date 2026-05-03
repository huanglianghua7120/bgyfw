package com.example.budget.utils;

public class PasswordGenerator {

    public static void main(String[] args) {
        String rawPassword = "admin123";
        String encodedPassword = PasswordUtils.encodePassword(rawPassword);
        System.out.println("密码: " + rawPassword);
        System.out.println("加密后: " + encodedPassword);
    }
}