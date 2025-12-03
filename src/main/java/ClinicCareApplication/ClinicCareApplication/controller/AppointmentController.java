package ClinicCareApplication.ClinicCareApplication.controller;


import ClinicCareApplication.ClinicCareApplication.dto.appointment.AppointmentRequestDto;
import ClinicCareApplication.ClinicCareApplication.dto.appointment.AppointmentResponseDto;
import ClinicCareApplication.ClinicCareApplication.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('RECEPTIONIST','PATIENT')")
    public ResponseEntity<AppointmentResponseDto> create(
            @RequestBody AppointmentRequestDto requestDto) {
        return ResponseEntity.ok(appointmentService.createAppointment(requestDto));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','RECEPTIONIST','PATIENT')")
    public ResponseEntity<AppointmentResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getAppointment(id));
    }

    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('DOCTOR','RECEPTIONIST')")
    public ResponseEntity<List<AppointmentResponseDto>> getForDoctor(
            @PathVariable Long doctorId,
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(appointmentService.getAppointmentsForDoctor(doctorId, date));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('DOCTOR','RECEPTIONIST','PATIENT')")
    public ResponseEntity<List<AppointmentResponseDto>> getForPatient(
            @PathVariable Long patientId) {
        return ResponseEntity.ok(appointmentService.getAppointmentsForPatient(patientId));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('RECEPTIONIST','PATIENT')")
    public ResponseEntity<AppointmentResponseDto> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.cancelAppointment(id));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<AppointmentResponseDto> complete(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.completeAppointment(id));
    }
}
