package br.com.vidaplus.sghss.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class AppointmentRequest {
    public UUID patientId;
    public UUID professionalId;
    public LocalDateTime dateTime;
}