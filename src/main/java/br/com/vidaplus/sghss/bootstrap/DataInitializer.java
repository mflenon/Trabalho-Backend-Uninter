package br.com.vidaplus.sghss.bootstrap;

import br.com.vidaplus.sghss.model.*;
import br.com.vidaplus.sghss.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ProfessionalRepository professionalRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, 
                           RoleRepository roleRepository,
                           ProfessionalRepository professionalRepository,
                           PatientRepository patientRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.professionalRepository = professionalRepository;
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Só roda se não tiver usuários cadastrados (para não duplicar dados ao reiniciar)
        if (userRepository.count() == 0) {
            
            // 1. Criar Roles (Perfis)
            Role roleAdmin = createRoleIfNotFound("ROLE_ADMIN");
            Role roleProfessional = createRoleIfNotFound("ROLE_PROFESSIONAL");
            Role rolePatient = createRoleIfNotFound("ROLE_PATIENT");

            // 2. Criar Usuário ADMIN
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456")); // Senha segura
            admin.setRoles(new HashSet<>(Collections.singletonList(roleAdmin)));
            userRepository.save(admin);
            System.out.println(">> Admin criado: user 'admin', senha '123456'");

            // 3. Criar um PROFISSIONAL (Médico)
            Professional doctor = new Professional();
            doctor.setName("Dr. House");
            doctor.setSpecialty("Diagnóstico");
            doctor.setRegisterNumber("CRM-12345");
            doctor.setActive(true);
            professionalRepository.save(doctor);

            // Criar o login para o Médico
            User docUser = new User();
            docUser.setUsername("medico");
            docUser.setPassword(passwordEncoder.encode("123456"));
            docUser.setRoles(new HashSet<>(Collections.singletonList(roleProfessional)));
            // Vínculo lógico (se sua classe User tiver o campo professionalId)
            // docUser.setProfessionalId(doctor.getId()); 
            userRepository.save(docUser);
            System.out.println(">> Médico criado: user 'medico', senha '123456'");

            // 4. Criar um PACIENTE
            Patient patient = new Patient();
            patient.setFullName("Fulano da Silva");
            patient.setCpf("111.222.333-44");
            patient.setEmail("fulano@email.com");
            patient.setBirthDate(LocalDate.of(1990, 5, 20));
            patientRepository.save(patient);

            // Criar o login para o Paciente
            User patUser = new User();
            patUser.setUsername("paciente");
            patUser.setPassword(passwordEncoder.encode("123456"));
            patUser.setRoles(new HashSet<>(Collections.singletonList(rolePatient)));
            patUser.setPatientId(patient.getId()); // Vínculo importante para o PatientController
            userRepository.save(patUser);
            System.out.println(">> Paciente criado: user 'paciente', senha '123456'");
        }
    }

    private Role createRoleIfNotFound(String name) {
        return roleRepository.findByName(name).orElseGet(() -> {
            Role newRole = new Role();
            newRole.setName(name);
            return roleRepository.save(newRole);
        });
    }
}