package com.example.patientconsent.controller;

import com.example.patientconsent.dto.PatientRegistrationDTO;
import com.example.patientconsent.dto.ConsentRequestDTO;
import com.example.patientconsent.entity.ConsentPerson;
import com.example.patientconsent.entity.Patient;
import com.example.patientconsent.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "*") // Allows React frontend to connect
public class PatientController {

    @Autowired
    private PatientRepository patientRepository;

    private static final Random random = new Random();

    @PostMapping("/register")
    public ResponseEntity<?> registerPatient(@RequestBody PatientRegistrationDTO dto) {
        Patient patient = new Patient();
        // Generate MR No
        String mrNo = String.format("0080%07d", random.nextInt(10000000));
        patient.setMrNo(mrNo);
        patient.setCnic(dto.getCnic());
        patient.setContactNumber(dto.getContactNumber());
        patient.setName(dto.getName());

        // Generate PIN
        String pin = String.format("%04d", random.nextInt(10000));
        patient.setPin(pin);

        patient.setConsentType(dto.getConsentType());
        patient.setConsentFor(dto.getConsentFor());

        // Generate Consent Token
        String token = UUID.randomUUID().toString();
        patient.setToken(token);

        // We use a generated secure string here to represent the passkey as stored in
        // DB.
        // If integrating SimpleWebAuthN biometrics fully, this receives the public key
        // representation.
        String passkey = "PK-" + UUID.randomUUID().toString() + "-" + System.currentTimeMillis();
        patient.setPasskey(passkey);

        ConsentPerson consentPerson = new ConsentPerson();
        if ("Self".equalsIgnoreCase(dto.getConsentFor())) {
            consentPerson.setName(dto.getName());
            consentPerson.setCnic(dto.getCnic());
            consentPerson.setContactNumber(dto.getContactNumber());
            consentPerson.setRelation("Self");
            consentPerson.setNotes(dto.getConsentNotes());
        } else {
            consentPerson.setName(dto.getConsentPersonName());
            consentPerson.setCnic(dto.getConsentPersonCnic());
            consentPerson.setContactNumber(dto.getConsentPersonContact());
            consentPerson.setRelation(dto.getConsentPersonRelation());
            consentPerson.setNotes(dto.getConsentNotes());
        }
        consentPerson.setPatient(patient);

        patient.setConsentPerson(consentPerson);

        patientRepository.save(patient);

        String hostAddress = "localhost";
        try {
            hostAddress = java.net.InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            // fallback to localhost
        }

        Map<String, Object> response = new HashMap<>();
        response.put("mrNo", mrNo);
        response.put("pin", pin);
        response.put("token", token);
        response.put("passkey", passkey);
        response.put("link", "http://" + hostAddress + ":3000/consent/" + token);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllPatients() {
        return ResponseEntity.ok(patientRepository.findAll());
    }

    @GetMapping("/consent-details/{token}")
    public ResponseEntity<?> getConsentDetails(@PathVariable String token) {
        Optional<Patient> patientOpt = patientRepository.findByToken(token);
        if (patientOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Invalid link / token");
        }
        Patient patient = patientOpt.get();

        Map<String, Object> response = new HashMap<>();
        response.put("mrNo", patient.getMrNo());
        response.put("patientName", patient.getName());
        response.put("consentPersonName", patient.getConsentPerson().getName());
        response.put("consentPersonRelation", patient.getConsentPerson().getRelation());
        response.put("consentNotes", patient.getConsentPerson().getNotes());
        response.put("consentGranted", patient.getConsentGranted());
        response.put("consentType", patient.getConsentType());
        response.put("consentFor", patient.getConsentFor());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/grant-consent")
    public ResponseEntity<?> grantConsent(@RequestBody ConsentRequestDTO dto) {
        Optional<Patient> patientOpt = patientRepository.findByToken(dto.getToken());
        if (patientOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid link / token"));
        }
        Patient patient = patientOpt.get();

        if (patient.getConsentGranted() != null && patient.getConsentGranted()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Consent already granted previously."));
        }

        if (!patient.getPin().equals(dto.getPin())) {
            return ResponseEntity.badRequest().body(Map.of("message", "wrong pin"));
        }

        if (dto.getWebauthnCredentialId() != null && !dto.getWebauthnCredentialId().isEmpty()) {
            patient.setWebauthnCredentialId(dto.getWebauthnCredentialId());
        }

        patient.setConsentGranted(true);
        patient.setConsentDate(LocalDateTime.now());
        patientRepository.save(patient);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Success");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pdf/{type}")
    public ResponseEntity<Resource> getConsentPdf(@PathVariable String type) {
        try {
            Path filePath = Paths.get("D:/ConsentForm").resolve(type + ".pdf").normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
