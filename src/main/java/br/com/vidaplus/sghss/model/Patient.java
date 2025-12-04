package br.com.vidaplus.sghss.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "patients")
public class Patient {
    @Id
    @GeneratedValue
    private UUID id;

    @NotBlank
    @Column(name = "full_name")
    private String fullName;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String cpf;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    private String email;
    private String phone;

    @Column(name = "consent_lgpd")
    private Boolean consentLgpd = false;

    // getters e setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public Boolean getConsentLgpd() { return consentLgpd; }
    public void setConsentLgpd(Boolean consentLgpd) { this.consentLgpd = consentLgpd; }
}
