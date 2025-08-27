package com.guibedan.springsecurity.controller.dto;

public record LoginResponse(String accessToken, Long expiresIn) {
}
