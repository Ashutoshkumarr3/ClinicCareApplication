package ClinicCareApplication.ClinicCareApplication.repository;

import ClinicCareApplication.ClinicCareApplication.entity.Appointment;
import ClinicCareApplication.ClinicCareApplication.entity.DoctorProfile;
import ClinicCareApplication.ClinicCareApplication.entity.PatientProfile;
import ClinicCareApplication.ClinicCareApplication.enums.AppointmentStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctorAndAppointmentDate(DoctorProfile doctor, LocalDate date);

    List<Appointment> findByPatient(PatientProfile patient);

    Optional<Appointment> findByDoctorAndAppointmentDateAndAppointmentTimeAndStatus(
            DoctorProfile doctor, LocalDate date, LocalTime time, AppointmentStatus status);
}