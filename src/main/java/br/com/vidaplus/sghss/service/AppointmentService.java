package br.com.vidaplus.sghss.service;

import br.com.vidaplus.sghss.exception.ConflictException;
import br.com.vidaplus.sghss.exception.ResourceNotFoundException;
import br.com.vidaplus.sghss.model.Appointment;
import br.com.vidaplus.sghss.model.Patient;
import br.com.vidaplus.sghss.model.Professional;
import br.com.vidaplus.sghss.repository.AppointmentRepository;
import br.com.vidaplus.sghss.repository.PatientRepository;
import br.com.vidaplus.sghss.repository.ProfessionalRepository;
import org.slf4j.Logger;         
import org.slf4j.LoggerFactory;  
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    // CRIAÇÃO MANUAL DO LOG (Para corrigir o erro "log cannot be resolved")
    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository repo;
    private final PatientRepository patientRepo;
    private final ProfessionalRepository professionalRepo;

    public AppointmentService(AppointmentRepository repo, PatientRepository pRepo, ProfessionalRepository profRepo) {
        this.repo = repo;
        this.patientRepo = pRepo;
        this.professionalRepo = profRepo;
    }

    @Transactional
    public Appointment create(UUID patientId, UUID professionalId, LocalDateTime dateTime) {
        // Log de Auditoria (RNF001) - Início da operação
        log.info("Iniciando agendamento. Paciente: {}, Profissional: {}, Data: {}", 
                 patientId, professionalId, dateTime);

        // Buscas de integridade (Paciente e Profissional devem existir)
        Patient patient = patientRepo.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente não encontrado"));
        
        Professional prof = professionalRepo.findById(professionalId)
                .orElseThrow(() -> new ResourceNotFoundException("Profissional não encontrado"));

        // Regra de Negócio Crítica (RF004): 
        // Verifica no banco se já existe agendamento para este médico neste horário exato
        if (repo.existsByProfessionalIdAndDateTime(professionalId, dateTime)) {
            log.warn("Tentativa de agendamento falhou: Horário ocupado. Médico: {}, Data: {}", 
                     professionalId, dateTime);
            throw new ConflictException("Profissional já possui consulta neste horário");
        }

        // Se passou na validação, monta e salva o objeto
        Appointment ap = new Appointment();
        ap.setPatient(patient);
        ap.setProfessional(prof);
        ap.setDateTime(dateTime);
        ap.setStatus("SCHEDULED");

        try {
            Appointment saved = repo.save(ap);
            log.info("Consulta agendada com sucesso. ID: {}", saved.getId());
            return saved;
        } catch (DataIntegrityViolationException ex) {
            log.error("Erro de integridade ao salvar consulta: {}", ex.getMessage());
            throw new ConflictException("Conflito: profissional já agendado nesse horário");
        }
    }

    public List<Appointment> listAll() {
        return repo.findAll();
    }

    public List<Appointment> findByPatient(UUID id) {
        return repo.findByPatientId(id);
    }

    public List<Appointment> findByProfessional(UUID id) {
        return repo.findByProfessionalId(id);
    }

    @Transactional
    public void cancel(UUID id) {
        log.info("Solicitação de cancelamento para consulta ID: {}", id);
        Appointment ap = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consulta não encontrada"));
        ap.setStatus("CANCELLED");
        repo.save(ap);
        log.info("Consulta {} cancelada com sucesso", id);
    }

    /**
     * Retorna os horários disponíveis (LocalTime) para o profissional em uma data.
     * - Horário padrão: 08:00 (inclusive) até 17:00 (exclusive)
     * - Slot: 30 minutos
     */
    public List<LocalTime> getAvailability(UUID professionalId, LocalDate date) {
        log.info("Verificando disponibilidade para Profissional {} na data {}", professionalId, date);

        if (!professionalRepo.existsById(professionalId)) {
            throw new ResourceNotFoundException("Profissional não encontrado");
        }

        LocalTime start = LocalTime.of(8, 0);
        LocalTime end = LocalTime.of(17, 0);
        Duration slot = Duration.ofMinutes(30);

        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.atTime(23, 59, 59);

        List<Appointment> appointments = repo.findByProfessionalIdAndDateTimeBetween(professionalId, dayStart, dayEnd);

        Set<LocalTime> busyTimes = appointments.stream()
                .map(a -> a.getDateTime().toLocalTime())
                .collect(Collectors.toSet());

        List<LocalTime> available = new ArrayList<>();

        for (LocalTime time = start; time.isBefore(end); time = time.plus(slot)) {
            if (!busyTimes.contains(time)) {
                available.add(time);
            }
        }

        return available;
    }
}