package br.com.vidaplus.sghss.service;

import br.com.vidaplus.sghss.exception.ResourceNotFoundException;
import br.com.vidaplus.sghss.model.Patient;
import br.com.vidaplus.sghss.model.Role;
import br.com.vidaplus.sghss.model.User;
import br.com.vidaplus.sghss.repository.PatientRepository;
import br.com.vidaplus.sghss.repository.RoleRepository;
import br.com.vidaplus.sghss.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class PatientService {
    private final PatientRepository repo;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public PatientService(PatientRepository repo,
                          UserRepository userRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Método existente: cria apenas o paciente (sem criar usuário).
     */
    public Patient create(Patient p) {
        if (p.getCpf() != null && repo.existsByCpf(p.getCpf())) {
            throw new IllegalArgumentException("CPF já cadastrado");
        }
        return repo.save(p);
    }

    /**
     * Novo método: cria paciente E cria um User vinculado ao paciente.
     * - username: string (ex: email)
     * - rawPassword: senha em texto claro (será encoded com BCrypt)
     * - roleName: ex "ROLE_PATIENT"
     *
     * Retorna o Patient criado.
     */
    @Transactional
    public Patient registerPatientAndUser(Patient p, String username, String rawPassword, String roleName) {
        // valida duplicidade de CPF
        if (p.getCpf() != null && repo.existsByCpf(p.getCpf())) {
            throw new IllegalArgumentException("CPF já cadastrado");
        }

        // 1) criar paciente
        Patient created = repo.save(p);

        // 2) validar role
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Role inexistente: " + roleName));

        // 3) criar user vinculado ao patientId
        User u = new User();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setPatientId(created.getId());
        u.setRoles(Set.of(role));
        userRepository.save(u);

        return created;
    }

    public Patient getById(UUID id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Paciente não encontrado"));
    }

    public List<Patient> listAll() { return repo.findAll(); }

    @Transactional
    public Patient update(UUID id, Patient updated) {
        Patient existing = getById(id);
        if (updated.getFullName() != null) existing.setFullName(updated.getFullName());
        if (updated.getEmail() != null) existing.setEmail(updated.getEmail());
        if (updated.getPhone() != null) existing.setPhone(updated.getPhone());
        if (updated.getBirthDate() != null) existing.setBirthDate(updated.getBirthDate());
        if (updated.getConsentLgpd() != null) existing.setConsentLgpd(updated.getConsentLgpd());
        return repo.save(existing);
    }

    public void delete(UUID id) {
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Paciente não encontrado");
        repo.deleteById(id);
    }
}
