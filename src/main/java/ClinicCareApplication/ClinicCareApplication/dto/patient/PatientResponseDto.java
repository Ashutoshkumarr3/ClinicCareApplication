package ClinicCareApplication.ClinicCareApplication.dto.patient;

import lombok.Data;

@Data
public class PatientResponseDto {
    private Long id;          // patient profile id
    private Long userId;
    private String name;
    private String email;
    private Integer age;
    private String gender;
    private String contactNumber;
    private String address;
    private String medicalHistory;
}
