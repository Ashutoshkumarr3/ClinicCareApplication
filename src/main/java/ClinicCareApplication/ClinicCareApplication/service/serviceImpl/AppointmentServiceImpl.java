package ClinicCareApplication.ClinicCareApplication.service.serviceImpl;


import ClinicCareApplication.ClinicCareApplication.dto.appointment.AppointmentRequestDto;
import ClinicCareApplication.ClinicCareApplication.dto.appointment.AppointmentResponseDto;
import ClinicCareApplication.ClinicCareApplication.entity.Appointment;
import ClinicCareApplication.ClinicCareApplication.entity.DoctorProfile;
import ClinicCareApplication.ClinicCareApplication.entity.PatientProfile;
import ClinicCareApplication.ClinicCareApplication.enums.AppointmentStatus;
import ClinicCareApplication.ClinicCareApplication.global.BadRequestException;
import ClinicCareApplication.ClinicCareApplication.global.ResourceNotFoundException;
import ClinicCareApplication.ClinicCareApplication.repository.AppointmentRepository;
import ClinicCareApplication.ClinicCareApplication.repository.DoctorProfileRepository;
import ClinicCareApplication.ClinicCareApplication.repository.PatientProfileRepository;
import ClinicCareApplication.ClinicCareApplication.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PatientProfileRepository patientProfileRepository;

    @Override
    public AppointmentResponseDto createAppointment(AppointmentRequestDto requestDto) {

        DoctorProfile doctor = doctorProfileRepository.findById(requestDto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor not found with id: " + requestDto.getDoctorId()));

        PatientProfile patient = patientProfileRepository.findById(requestDto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with id: " + requestDto.getPatientId()));

        // Basic validation
        if (requestDto.getAppointmentDate() == null) {
            throw new BadRequestException("Appointment date is required");
        }
        if (requestDto.getAppointmentTime() == null) {
            throw new BadRequestException("Appointment time is required");
        }

        // Past date/time check (optional)
        if (requestDto.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Cannot book appointment in the past");
        }

        // Time slot conflict check
        appointmentRepository
                .findByDoctorAndAppointmentDateAndAppointmentTimeAndStatus(
                        doctor,
                        requestDto.getAppointmentDate(),
                        requestDto.getAppointmentTime(),
                        AppointmentStatus.BOOKED
                ).ifPresent(existing -> {
                    throw new BadRequestException("Doctor already has a booked appointment at this time");
                });

        // Create appointment
        Appointment appointment = Appointment.builder()
                .doctor(doctor)
                .patient(patient)
                .appointmentDate(requestDto.getAppointmentDate())
                .appointmentTime(requestDto.getAppointmentTime())
                .reason(requestDto.getReason())
                .status(AppointmentStatus.BOOKED)
                .build();

        appointmentRepository.save(appointment);

        return mapToResponseDto(appointment);
    }

    @Override
    public AppointmentResponseDto getAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
        return mapToResponseDto(appointment);
    }

    @Override
    public List<AppointmentResponseDto> getAppointmentsForDoctor(Long doctorId, LocalDate date) {

        DoctorProfile doctor = doctorProfileRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        List<Appointment> list = appointmentRepository.findByDoctorAndAppointmentDate(doctor, date);

        return list.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponseDto> getAppointmentsForPatient(Long patientId) {

        PatientProfile patient = patientProfileRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));

        List<Appointment> list = appointmentRepository.findByPatient(patient);

        return list.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public AppointmentResponseDto cancelAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BadRequestException("Appointment already cancelled");
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BadRequestException("Cannot cancel a completed appointment");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        return mapToResponseDto(appointment);
    }

    @Override
    public AppointmentResponseDto completeAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BadRequestException("Cannot complete a cancelled appointment");
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BadRequestException("Appointment already completed");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        return mapToResponseDto(appointment);
    }

    private AppointmentResponseDto mapToResponseDto(Appointment appointment) {
        AppointmentResponseDto dto = new AppointmentResponseDto();
        dto.setId(appointment.getId());
        dto.setDoctorId(appointment.getDoctor().getId());
        dto.setDoctorName(appointment.getDoctor().getUser().getName());
        dto.setPatientId(appointment.getPatient().getId());
        dto.setPatientName(appointment.getPatient().getUser().getName());
        dto.setAppointmentDate(appointment.getAppointmentDate());
        dto.setAppointmentTime(appointment.getAppointmentTime());
        dto.setReason(appointment.getReason());
        dto.setStatus(appointment.getStatus());
        return dto;
    }
}
