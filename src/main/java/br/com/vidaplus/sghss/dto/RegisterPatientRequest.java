package br.com.vidaplus.sghss.dto;

public class RegisterPatientRequest {
    public String fullName;
    public String cpf;
    public String birthDate; // 
    public String email;
    public String phone;
    public Boolean consentLgpd;

    // Conta / login
    public String username; // ex: email
    public String password;
}
