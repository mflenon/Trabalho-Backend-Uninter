package br.com.vidaplus.sghss.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

public class PatientRequest {
    @NotBlank(message = "Nome é obrigatório")
    public String fullName;

    @NotBlank(message = "CPF é obrigatório")
    @Pattern(regexp = "\\d{11}", message = "CPF deve ter 11 dígitos numéricos")
    public String cpf;

    public LocalDate birthDate;
    public String email;
    public String phone;
    public Boolean consentLgpd;
}
