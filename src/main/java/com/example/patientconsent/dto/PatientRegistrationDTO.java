package com.example.patientconsent.dto;

import lombok.Data;

@Data
public class PatientRegistrationDTO {
    private String cnic;
    private String contactNumber;
    private String name;

    private String consentPersonName;
    private String consentPersonCnic;
    private String consentPersonContact;
    private String consentPersonRelation;
    private String consentNotes;
    
    private String consentType;
    private String consentFor;
}
