package br.com.vidaplus.sghss.controller;

import br.com.vidaplus.sghss.dto.AppointmentRequest;
import br.com.vidaplus.sghss.model.Appointment;
import br.com.vidaplus.sghss.service.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/appointments") // AQUI ESTAVA O PROBLEMA (Faltava mapear essa rota)
public class AppointmentController {

    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    // RF004 - Agendar Consulta
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_PATIENT','ROLE_PROFESSIONAL')")
    public ResponseEntity<Appointment> schedule(@RequestBody AppointmentRequest req) {
        
        Appointment created = service.create(
                req.patientId,
                req.professionalId,
                req.dateTime
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Listar todas (Apenas Admin ou Profissional)
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_PROFESSIONAL')")
    public List<Appointment> listAll() {
        return service.listAll();
    }

    // Cancelar Consulta
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_PATIENT')")
    public ResponseEntity<Void> cancel(@PathVariable UUID id) {
        service.cancel(id);
        return ResponseEntity.noContent().build();
    }
}