package ClinicCareApplication.ClinicCareApplication.controller;

import ClinicCareApplication.ClinicCareApplication.dto.patient.PatientRequestDto;
import ClinicCareApplication.ClinicCareApplication.dto.patient.PatientResponseDto;
import ClinicCareApplication.ClinicCareApplication.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @PostMapping
    @PreAuthorize("hasAnyRole('RECEPTIONIST','ADMIN')")
    public ResponseEntity<PatientResponseDto> create(@RequestBody PatientRequestDto requestDto) {
        return ResponseEntity.ok(patientService.createPatient(requestDto));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','RECEPTIONIST','PATIENT')")
    public ResponseEntity<PatientResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(patientService.getPatientById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECEPTIONIST','ADMIN')")
    public ResponseEntity<PatientResponseDto> update(
            @PathVariable Long id,
            @RequestBody PatientRequestDto requestDto) {
        return ResponseEntity.ok(patientService.updatePatient(id, requestDto));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DOCTOR','RECEPTIONIST','ADMIN')")
    public ResponseEntity<List<PatientResponseDto>> getAll(
            @RequestParam(required = false) String name) {
        return ResponseEntity.ok(patientService.getAllPatients(name));
    }
}
