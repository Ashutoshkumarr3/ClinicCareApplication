package ClinicCareApplication.ClinicCareApplication.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "doctor_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String specialization;
    private Integer experienceYears;
    private String clinicName;

    @Column(length = 1000)
    private String availableTimeSlots; // e.g. JSON string
}