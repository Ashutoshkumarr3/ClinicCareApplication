package ClinicCareApplication.ClinicCareApplication.repository;

import ClinicCareApplication.ClinicCareApplication.entity.PatientProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientProfileRepository extends JpaRepository<PatientProfile, Long> {
}