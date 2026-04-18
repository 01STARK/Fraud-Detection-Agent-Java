package com.frauddetection.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TransactionRequest {

    @NotBlank
    private String txnId;

    @NotBlank
    private String sender;

    @NotBlank
    private String receiver;

    @Positive
    private double amount;

    @NotBlank
    private String country;

    @NotBlank
    private String category;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;
}
