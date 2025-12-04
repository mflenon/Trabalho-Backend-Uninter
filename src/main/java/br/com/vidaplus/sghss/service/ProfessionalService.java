package br.com.vidaplus.sghss.service;

import br.com.vidaplus.sghss.dto.RegisterProfessionalRequest; // Import do DTO
import br.com.vidaplus.sghss.exception.ConflictException;     // Import da Exceção correta
import br.com.vidaplus.sghss.exception.ResourceNotFoundException;
import br.com.vidaplus.sghss.model.Professional;
import br.com.vidaplus.sghss.model.Role;
import br.com.vidaplus.sghss.model.User;
import br.com.vidaplus.sghss.repository.ProfessionalRepository;
import br.com.vidaplus.sghss.repository.RoleRepository;
import br.com.vidaplus.sghss.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ProfessionalService {

    private final ProfessionalRepository repo;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfessionalService(ProfessionalRepository repo,
                               UserRepository userRepository,
                               RoleRepository roleRepository,
                               PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Criação simples usada pelo ProfessionalController
     * Recebe o DTO, converte e salva.
     */
    @Transactional
    public Professional create(RegisterProfessionalRequest req) {
        // Validação: usa o método novo existsByRegisterNumber
        if (repo.existsByRegisterNumber(req.crm)) {
            throw new ConflictException("CRM/Registro já cadastrado");
        }

        Professional p = new Professional();
        p.setName(req.name);
        p.setSpecialty(req.specialty);
        
        // Correção: Mapeia o 'crm' do DTO para 'registerNumber' da Entidade
        p.setRegisterNumber(req.crm);
        
        p.setPhone(req.phone);
        p.setActive(true);

        return repo.save(p);
    }

    public Professional getById(UUID id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profissional não encontrado"));
    }

    public List<Professional> listAll() { 
        return repo.findAll(); 
    }

    public void delete(UUID id) {
        if (!repo.existsById(id)) {
            throw new ResourceNotFoundException("Profissional não encontrado");
        }
        repo.deleteById(id);
    }

    /**
     * Método avançado: Cria o Profissional E o Usuário de Login ao mesmo tempo.
     * Útil se você quiser criar telas de "Cadastro de Médico" que já geram login.
     */
    @Transactional
    public Professional registerProfessionalAndUser(Professional p, String username, String rawPassword, String roleName) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username obrigatório");
        if (rawPassword == null || rawPassword.length() < 6) throw new IllegalArgumentException("Password inválido (min 6 caracteres)");

        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Username já existe");
        }

        // Correção: usa getRegisterNumber e existsByRegisterNumber
        if (p.getRegisterNumber() != null && repo.existsByRegisterNumber(p.getRegisterNumber())) {
            throw new ConflictException("CRM/Registro já cadastrado");
        }

        // Salva o profissional primeiro
        Professional created = repo.save(p);

        // Busca a Role
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role inexistente: " + roleName));

        // Cria o usuário vinculado
        User u = new User();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setProfessionalId(created.getId()); // Vincula ao ID do profissional criado
        u.setRoles(Set.of(role));

        try {
            userRepository.save(u);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Conflito ao criar usuário: " + ex.getMessage());
        }

        return created;
    }
}