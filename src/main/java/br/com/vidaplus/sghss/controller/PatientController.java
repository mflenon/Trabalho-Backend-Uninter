package br.com.vidaplus.sghss.controller;

import br.com.vidaplus.sghss.dto.RegisterPatientRequest;
import br.com.vidaplus.sghss.exception.ResourceNotFoundException;
import br.com.vidaplus.sghss.model.Patient;
import br.com.vidaplus.sghss.model.User;
import br.com.vidaplus.sghss.repository.UserRepository;
import br.com.vidaplus.sghss.service.PatientService;
import br.com.vidaplus.sghss.util.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/patients") // Padronizado para bater com /professionals
public class PatientController {

    private final PatientService service;
    private final UserRepository userRepository;

    public PatientController(PatientService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    /**
     * RF001 - Cadastro Público
     * Qualquer pessoa (sem login) pode se cadastrar.
     * Recebe um DTO (RegisterPatientRequest) para não expor a entidade completa.
     */
    @PostMapping("/register")
    public ResponseEntity<Patient> register(@RequestBody RegisterPatientRequest req) {
        
        // 1. Converte o DTO (dados que vêm da tela) para a Entidade (dados do banco)
        Patient p = new Patient();
        p.setFullName(req.fullName);
        p.setCpf(req.cpf);
        p.setEmail(req.email);
        p.setPhone(req.phone);
        
        // Tratamento de data (evita erro se vier vazio)
        if (req.birthDate != null && !req.birthDate.isBlank()) {
            p.setBirthDate(LocalDate.parse(req.birthDate));
        }
        
        // Define consentimento (RNF004 - LGPD)
        p.setConsentLgpd(req.consentLgpd != null ? req.consentLgpd : Boolean.FALSE);

        // 2. Chama o serviço que cria o Paciente E o Usuário de acesso
        Patient created = service.registerPatientAndUser(
                p,
                req.username,
                req.password,
                "ROLE_PATIENT" // Define o perfil automaticamente
        );

        // Retorna 201 Created
        return ResponseEntity
                .created(URI.create("/patients/" + created.getId()))
                .body(created);
    }

    /**
     * Listagem Geral (RF001)
     * Apenas ADMIN e PROFISSIONAL podem ver a lista de todos os pacientes.
     * Um paciente comum não deve ver a lista de outros pacientes (Privacidade).
     */
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_PROFESSIONAL')")
    @GetMapping
    public List<Patient> listAll() {
        return service.listAll();
    }

    /**
     * Consultar Paciente por ID (RF001 + RNF004 Segurança/Privacidade)
     * Lógica: 
     * - Médicos/Admins podem ver qualquer um.
     * - O Paciente só pode ver a SI MESMO.
     */
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_PROFESSIONAL','ROLE_PATIENT')")
    @GetMapping("/{id}")
    public ResponseEntity<Patient> get(@PathVariable UUID id) {

        // 1. Descobre quem está logado
        String username = SecurityUtils.getLoggedUsername();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário logado não encontrado no banco"));

        // 2. Verifica se é Staff (Admin ou Médico)
        boolean isStaff = currentUser.getRoles().stream()
                .anyMatch(r -> r.getName().equals("ROLE_ADMIN") || r.getName().equals("ROLE_PROFESSIONAL"));

        // 3. Verifica se o usuário logado é o dono do ID solicitado
        boolean isOwner = currentUser.getPatientId() != null && currentUser.getPatientId().equals(id);

        // 4. Decide se libera ou bloqueia
        if (isStaff || isOwner) {
            return ResponseEntity.ok(service.getById(id));
        } else {
            // Se tentar acessar dados de outro paciente -> 403 Forbidden
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    /**
     * Endpoint administrativo para criação manual (se necessário)
     */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<Patient> createAdmin(@RequestBody Patient p) {
        Patient created = service.create(p);
        return ResponseEntity.created(URI.create("/patients/" + created.getId())).body(created);
    }

    /**
     * Deletar paciente (Apenas Admin)
     */
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}