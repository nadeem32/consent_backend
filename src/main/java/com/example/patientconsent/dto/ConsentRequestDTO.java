package com.example.patientconsent.dto;

import lombok.Data;

@Data
public class ConsentRequestDTO {
    private String token;
    private String pin;
    private String webauthnCredentialId;
}
