package ClinicCareApplication.ClinicCareApplication.dto.appointment;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;


@Data
public class AppointmentRequestDto {
    private Long doctorId;
    private Long patientId;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String reason;
}