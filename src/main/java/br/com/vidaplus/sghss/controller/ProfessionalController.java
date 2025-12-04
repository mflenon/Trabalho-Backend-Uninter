package br.com.vidaplus.sghss.controller;

import br.com.vidaplus.sghss.dto.RegisterProfessionalRequest;
import br.com.vidaplus.sghss.exception.ResourceNotFoundException;
import br.com.vidaplus.sghss.model.Professional;
import br.com.vidaplus.sghss.model.User;
import br.com.vidaplus.sghss.repository.UserRepository;
import br.com.vidaplus.sghss.service.AppointmentService;
import br.com.vidaplus.sghss.service.ProfessionalService;
import br.com.vidaplus.sghss.util.SecurityUtils;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/professionals") // Padronizado (removemos o /api/v1 para facilitar)
public class ProfessionalController {

    private final ProfessionalService service;
    private final UserRepository userRepository;
    private final AppointmentService appointmentService;

    public ProfessionalController(ProfessionalService service,
                                  UserRepository userRepository,
                                  AppointmentService appointmentService) {
        this.service = service;
        this.userRepository = userRepository;
        this.appointmentService = appointmentService;
    }

    // -------------------------------------------------------
    // RF002 - Listagem (Admin e Profissionais)
    // -------------------------------------------------------
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_PROFESSIONAL')")
    @GetMapping
    public List<Professional> list() {
        return service.listAll();
    }

    // -------------------------------------------------------
    // RF002 - Cadastro Simples (Apenas Cria o Médico)
    // -------------------------------------------------------
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    // CORREÇÃO: Recebe o DTO (RegisterProfessionalRequest) e não a Entidade direto
    public ResponseEntity<Professional> create(@RequestBody RegisterProfessionalRequest req) {
        Professional created = service.create(req);
        return ResponseEntity.created(URI.create("/professionals/" + created.getId())).body(created);
    }

    // -------------------------------------------------------
    // Cadastro Avançado (Médico + Usuário de Login)
    // -------------------------------------------------------
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<Professional> register(@RequestBody RegisterProfessionalRequest req) {
        
        // Mapeamento manual DTO -> Entidade
        Professional prof = new Professional();
        prof.setName(req.name);
        prof.setSpecialty(req.specialty);
        
        // CORREÇÃO: Usamos setRegisterNumber pegando o CRM do DTO
        prof.setRegisterNumber(req.crm);
        
        // CORREÇÃO: Faltava setar o telefone e ativar
        prof.setPhone(req.phone);
        prof.setActive(true);

        // Chama o serviço complexo que cria médico e usuário numa transação só
        Professional created = service.registerProfessionalAndUser(
                prof,
                req.username,
                req.password,
                "ROLE_PROFESSIONAL"
        );

        return ResponseEntity.created(URI.create("/professionals/" + created.getId()))
                .body(created);
    }

    // -------------------------------------------------------
    // Visualizar Detalhes (Regra de Segurança)
    // -------------------------------------------------------
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_PROFESSIONAL')")
    @GetMapping("/{id}")
    public ResponseEntity<Professional> get(@PathVariable UUID id) {

        String username = SecurityUtils.getLoggedUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        boolean isAdmin = user.getRoles().stream()
                .anyMatch(r -> "ROLE_ADMIN".equals(r.getName()));

        if (isAdmin) {
            return ResponseEntity.ok(service.getById(id));
        }

        // PROFESSIONAL só acessa seu próprio registro
        if (user.getProfessionalId() != null && user.getProfessionalId().equals(id)) {
            return ResponseEntity.ok(service.getById(id));
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    // -------------------------------------------------------
    // RF005 - Listar Disponibilidade
    // -------------------------------------------------------
    @GetMapping("/{id}/availability")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<LocalTime>> getAvailability(
            @PathVariable("id") UUID id,
            // CORREÇÃO: Usamos @DateTimeFormat para o Spring converter a String automaticamente
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<LocalTime> times = appointmentService.getAvailability(id, date);
        return ResponseEntity.ok(times);
    }

    // -------------------------------------------------------
    // Deletar
    // -------------------------------------------------------
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}