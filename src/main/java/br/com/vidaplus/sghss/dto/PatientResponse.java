package br.com.vidaplus.sghss.dto;

import java.time.LocalDate;
import java.util.UUID;

public class PatientResponse {
    public UUID id;
    public String fullName;
    public String cpf;
    public LocalDate birthDate;
    public String email;
    public String phone;
    public Boolean consentLgpd;
}
