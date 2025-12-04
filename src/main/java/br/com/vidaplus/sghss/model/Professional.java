package br.com.vidaplus.sghss.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

@Entity
@Table(name = "professionals")
public class Professional {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotBlank(message = "O nome é obrigatório")
    private String name;

    @NotBlank(message = "A especialidade é obrigatória")
    private String specialty;

    // Nome correto para alinhar com o DataInitializer
    @Column(unique = true, nullable = false)
    private String registerNumber; 

    private String phone;

    private boolean active = true;

    // --- CONSTRUTORES ---
    public Professional() {}

    public Professional(UUID id, String name, String specialty, String registerNumber, String phone, boolean active) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.registerNumber = registerNumber;
        this.phone = phone;
        this.active = active;
    }

    // --- GETTERS E SETTERS MANUAIS (Para resolver o erro "undefined") ---

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    // ATENÇÃO AQUI: O nome do método é getRegisterNumber, não getCrm
    public String getRegisterNumber() { return registerNumber; }
    public void setRegisterNumber(String registerNumber) { this.registerNumber = registerNumber; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}