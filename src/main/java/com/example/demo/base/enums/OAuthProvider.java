package com.example.demo.base.enums;

public enum OAuthProvider {
    KAKAO,
    LINE,
    GOOGLE;

    public static OAuthProvider fromRegistrationId(String registrationId){
        if (registrationId == null) throw new IllegalArgumentException("registrationId is null");
        return switch (registrationId.toLowerCase()) {
            case "kakao" -> KAKAO;
            case "line" -> LINE;
            case "google" -> GOOGLE;
            default -> throw new IllegalArgumentException("Unsupported provider: " + registrationId);
        };

    }



}
