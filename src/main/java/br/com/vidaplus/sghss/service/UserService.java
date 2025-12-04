package br.com.vidaplus.sghss.service;

import br.com.vidaplus.sghss.model.Role;
import br.com.vidaplus.sghss.model.User;
import br.com.vidaplus.sghss.repository.RoleRepository;
import br.com.vidaplus.sghss.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepo, RoleRepository roleRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Método genérico usado para criar usuários do tipo ADMIN, PROFESSIONAL etc.
     */
    @Transactional
    public User register(String username, String rawPassword, String roleName) {
        if (userRepo.existsByUsername(username)) {
            throw new IllegalArgumentException("Username já existe");
        }
        Role role = roleRepo.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Role inexistente"));

        User u = new User();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRoles(Collections.singleton(role));

        return userRepo.save(u);
    }

    /**
     *    Novo método específico para criar USER de PACIENTE
     *    com vínculo ao patientId.
     */
    @Transactional
    public User registerPatientUser(String username, String rawPassword, UUID patientId) {
        if (userRepo.existsByUsername(username)) {
            throw new IllegalArgumentException("Username já existe");
        }

        Role role = roleRepo.findByName("ROLE_PATIENT")
                .orElseThrow(() -> new IllegalArgumentException("Role ROLE_PATIENT não encontrada"));

        User u = new User();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRoles(Collections.singleton(role));

        // 🔥 Parte importante: vínculo User -> Patient
        u.setPatientId(patientId);

        return userRepo.save(u);
    }
}
