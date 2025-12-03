package ClinicCareApplication.ClinicCareApplication.dto.patient;

import lombok.Data;

@Data
public class PatientRequestDto {
    private String name;
    private String email;     // for user
    private String password;  // initial password
    private Integer age;
    private String gender;
    private String contactNumber;
    private String address;
    private String medicalHistory;
}