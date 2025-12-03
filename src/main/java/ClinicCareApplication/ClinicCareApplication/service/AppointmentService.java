package ClinicCareApplication.ClinicCareApplication.service;

import ClinicCareApplication.ClinicCareApplication.dto.appointment.AppointmentRequestDto;
import ClinicCareApplication.ClinicCareApplication.dto.appointment.AppointmentResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {

    AppointmentResponseDto createAppointment(AppointmentRequestDto requestDto);

    AppointmentResponseDto getAppointment(Long id);

    List<AppointmentResponseDto> getAppointmentsForDoctor(Long doctorId, LocalDate date);

    List<AppointmentResponseDto> getAppointmentsForPatient(Long patientId);

    AppointmentResponseDto cancelAppointment(Long id);

    AppointmentResponseDto completeAppointment(Long id);
}