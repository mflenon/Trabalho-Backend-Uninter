package br.com.vidaplus.sghss.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.vidaplus.sghss.model.Appointment;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    // CORREÇÃO AQUI: Mudamos de 'Date' para 'DateTime' para bater com sua Entidade
    // E usamos 'ProfessionalId' para o Spring navegar até o ID do médico automaticamente
    boolean existsByProfessionalIdAndDateTime(UUID professionalId, LocalDateTime dateTime);

    // Seus outros métodos (mantive igual)
    List<Appointment> findByProfessionalId(UUID professionalId);
    List<Appointment> findByPatientId(UUID patientId);
    List<Appointment> findByProfessionalIdAndDateTimeBetween(UUID professionalId, LocalDateTime start, LocalDateTime end);
}