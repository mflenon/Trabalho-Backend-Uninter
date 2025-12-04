package br.com.vidaplus.sghss.controller;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.vidaplus.sghss.dto.AuthRequest;
import br.com.vidaplus.sghss.dto.AuthResponse;
import br.com.vidaplus.sghss.dto.RegisterPatientRequest;
import br.com.vidaplus.sghss.model.Patient;
import br.com.vidaplus.sghss.model.User;
import br.com.vidaplus.sghss.repository.PatientRepository;
import br.com.vidaplus.sghss.repository.UserRepository;
import br.com.vidaplus.sghss.security.JwtUtil;
import br.com.vidaplus.sghss.service.PatientService;
import br.com.vidaplus.sghss.service.UserService;
import jakarta.validation.Valid;



@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final UserRepository userRepository;

    // Você pode usar PatientService (recomendado) ou PatientRepository diretamente
    private final PatientService patientService;           // preferido
    private final PatientRepository patientRepository;     // fallback (pode ser null se usar PatientService)

    public AuthController(AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          UserService userService,
                          UserRepository userRepository,
                          PatientService patientService,
                          PatientRepository patientRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.userRepository = userRepository;
        this.patientService = patientService;
        this.patientRepository = patientRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        try {
            UsernamePasswordAuthenticationToken authInput =
                    new UsernamePasswordAuthenticationToken(req.username, req.password);
            Authentication auth = authenticationManager.authenticate(authInput);
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciais inválidas"));
        }

        String token = jwtUtil.generateToken(req.username);
        return ResponseEntity.ok(new AuthResponse(token));
    }

    /**
     * /auth/register-patient
     * Cria Patient + User (ROLE_PATIENT) e retorna ids.
     *
     * Se você tiver PatientService, ele será usado; caso contrário, será usado PatientRepository.
     */
    @PostMapping("/register-patient")
    public ResponseEntity<?> registerPatient(@RequestBody @Valid RegisterPatientRequest req) {
        // 1) Validar username já existente
        if (userRepository.existsByUsername(req.username)) {
            return ResponseEntity.status(409).body(Map.of("error", "Username já existe"));
        }

        // 2) Criar paciente
        Patient createdPatient;
        try {
            Patient p = new Patient();
            // usar fullName (correção)
            p.setFullName(req.fullName);
            p.setCpf(req.cpf);
            p.setEmail(req.email);
            p.setPhone(req.phone);

            // tentar popular birthDate se existir setter que aceite LocalDate
            if (req.birthDate != null && !req.birthDate.isBlank()) {
                try {
                    java.time.LocalDate bd = java.time.LocalDate.parse(req.birthDate.trim());
                    try {
                        var m = p.getClass().getMethod("setBirthDate", java.time.LocalDate.class);
                        m.invoke(p, bd);
                    } catch (NoSuchMethodException ignore) {
                        // se Patient usa String para birthDate, tenta setter com String
                        try {
                            var m2 = p.getClass().getMethod("setBirthDate", String.class);
                            m2.invoke(p, req.birthDate.trim());
                        } catch (Exception ignore2) { /* ignora */ }
                    }
                } catch (java.time.format.DateTimeParseException ex) {
                    return ResponseEntity.badRequest().body(Map.of("error", "birthDate inválida, use YYYY-MM-DD"));
                }
            }

            // consentLgpd: tenta setar se existir
            try {
                var m = p.getClass().getMethod("setConsentLgpd", Boolean.class);
                m.invoke(p, req.consentLgpd != null ? req.consentLgpd : Boolean.FALSE);
            } catch (Exception ignore) { /* ignora se não existir */ }

            // salvar via service se tiver, senão repo (fallback)
            if (patientService != null) {
                createdPatient = patientService.create(p);
            } else {
                createdPatient = patientRepository.save(p);
            }
        } catch (Exception ex) {
            return ResponseEntity.status(400).body(Map.of("error", "Erro ao criar paciente", "detail", ex.getMessage()));
        }

        // 3) Criar usuário vinculado ao patient (ROLE_PATIENT)
        User createdUser;
        try {
            createdUser = userService.registerPatientUser(req.username, req.password, createdPatient.getId());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(400).body(Map.of("error", ex.getMessage()));
        }

        // 4) retorna 201 com ids
        return ResponseEntity.created(URI.create("/auth/register-patient"))
                .body(Map.of(
                        "userId", createdUser.getId(),
                        "patientId", createdPatient.getId(),
                        "username", createdUser.getUsername()
                ));
    }
    
    
//debug
//    @GetMapping("/debug/whoami")
//    public ResponseEntity<?> whoami() {
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        Map<String,Object> m = new HashMap<>();
//        m.put("authenticated", auth != null && auth.isAuthenticated());
//        m.put("name", auth == null ? null : auth.getName());
//        m.put("principal_class", auth == null ? null : auth.getPrincipal().getClass().getName());
//        m.put("principal", auth == null ? null : auth.getPrincipal().toString());
//        m.put("authorities", auth == null ? null : auth.getAuthorities());
//        return ResponseEntity.ok(m);
//    }
}
