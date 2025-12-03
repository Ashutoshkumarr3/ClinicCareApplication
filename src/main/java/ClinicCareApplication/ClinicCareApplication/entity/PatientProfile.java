package ClinicCareApplication.ClinicCareApplication.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "patient_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Integer age;
    private String gender;
    private String contactNumber;
    private String address;

    @Column(length = 1000)
    private String medicalHistory;
}