package ClinicCareApplication.ClinicCareApplication.service;

import ClinicCareApplication.ClinicCareApplication.dto.patient.PatientRequestDto;
import ClinicCareApplication.ClinicCareApplication.dto.patient.PatientResponseDto;

import java.util.List;

public interface PatientService {

    PatientResponseDto createPatient(PatientRequestDto requestDto);

    PatientResponseDto getPatientById(Long id);

    PatientResponseDto updatePatient(Long id, PatientRequestDto requestDto);

    List<PatientResponseDto> getAllPatients(String name);
}