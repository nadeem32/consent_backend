package com.example.patientconsent.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "patients")

public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String mrNo;

    private String cnic;
    private String contactNumber;
    private String name;

    // Generated PIN for consent access
    private String pin;

    // Token for shareable link
    @Column(unique = true)
    private String token;

    // Passkey information (FIDO2 or generated string)
    @Column(length = 1000)
    private String passkey;

    // Used if WebAuthN standard is strictly tested
    @Lob
    private String webauthnCredentialId;
    @Lob
    private String webauthnPublicKey;

    @OneToOne(mappedBy = "patient", cascade = CascadeType.ALL)
    private ConsentPerson consentPerson;

    private Boolean consentGranted = false;
    private LocalDateTime consentDate;

    private String consentType;
    private String consentFor;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMrNo() {
        return mrNo;
    }

    public void setMrNo(String mrNo) {
        this.mrNo = mrNo;
    }

    public String getCnic() {
        return cnic;
    }

    public void setCnic(String cnic) {
        this.cnic = cnic;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getPasskey() {
        return passkey;
    }

    public void setPasskey(String passkey) {
        this.passkey = passkey;
    }

    public String getWebauthnCredentialId() {
        return webauthnCredentialId;
    }

    public void setWebauthnCredentialId(String webauthnCredentialId) {
        this.webauthnCredentialId = webauthnCredentialId;
    }

    public String getWebauthnPublicKey() {
        return webauthnPublicKey;
    }

    public void setWebauthnPublicKey(String webauthnPublicKey) {
        this.webauthnPublicKey = webauthnPublicKey;
    }

    public ConsentPerson getConsentPerson() {
        return consentPerson;
    }

    public void setConsentPerson(ConsentPerson consentPerson) {
        this.consentPerson = consentPerson;
    }

    public Boolean getConsentGranted() {
        return consentGranted;
    }

    public void setConsentGranted(Boolean consentGranted) {
        this.consentGranted = consentGranted;
    }

    public LocalDateTime getConsentDate() {
        return consentDate;
    }

    public void setConsentDate(LocalDateTime consentDate) {
        this.consentDate = consentDate;
    }

    public String getConsentType() {
        return consentType;
    }

    public void setConsentType(String consentType) {
        this.consentType = consentType;
    }

    public String getConsentFor() {
        return consentFor;
    }

    public void setConsentFor(String consentFor) {
        this.consentFor = consentFor;
    }

}
