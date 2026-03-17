package br.com.pixgatelayeradapter.requests;

public record ErrorResponse(
        String code,
        String message
) { }
