package ClinicCareApplication.ClinicCareApplication.service.serviceImpl;

import ClinicCareApplication.ClinicCareApplication.dto.patient.PatientRequestDto;
import ClinicCareApplication.ClinicCareApplication.dto.patient.PatientResponseDto;
import ClinicCareApplication.ClinicCareApplication.entity.PatientProfile;
import ClinicCareApplication.ClinicCareApplication.entity.User;
import ClinicCareApplication.ClinicCareApplication.enums.Role;
import ClinicCareApplication.ClinicCareApplication.global.BadRequestException;
import ClinicCareApplication.ClinicCareApplication.global.ResourceNotFoundException;
import ClinicCareApplication.ClinicCareApplication.repository.PatientProfileRepository;
import ClinicCareApplication.ClinicCareApplication.repository.UserRepository;
import ClinicCareApplication.ClinicCareApplication.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final UserRepository userRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PatientResponseDto createPatient(PatientRequestDto requestDto) {

        if (!StringUtils.hasText(requestDto.getEmail())) {
            throw new BadRequestException("Email is required for patient user");
        }

        userRepository.findByEmail(requestDto.getEmail())
                .ifPresent(u -> {
                    throw new BadRequestException("Email already in use: " + requestDto.getEmail());
                });

        if (!StringUtils.hasText(requestDto.getPassword())) {
            throw new BadRequestException("Password is required for patient user");
        }

        // 1. Create User (ROLE_PATIENT)
        User user = User.builder()
                .name(requestDto.getName())
                .email(requestDto.getEmail())
                .passwordHash(passwordEncoder.encode(requestDto.getPassword()))
                .role(Role.ROLE_PATIENT)
                .active(true)
                .build();

        userRepository.save(user);

        // 2. Create PatientProfile
        PatientProfile profile = PatientProfile.builder()
                .user(user)
                .age(requestDto.getAge())
                .gender(requestDto.getGender())
                .contactNumber(requestDto.getContactNumber())
                .address(requestDto.getAddress())
                .medicalHistory(requestDto.getMedicalHistory())
                .build();

        patientProfileRepository.save(profile);

        return mapToResponseDto(profile);
    }

    @Override
    public PatientResponseDto getPatientById(Long id) {

        PatientProfile profile = patientProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));

        return mapToResponseDto(profile);
    }

    @Override
    public PatientResponseDto updatePatient(Long id, PatientRequestDto requestDto) {

        PatientProfile profile = patientProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));

        // basic updates
        profile.setAge(requestDto.getAge());
        profile.setGender(requestDto.getGender());
        profile.setContactNumber(requestDto.getContactNumber());
        profile.setAddress(requestDto.getAddress());
        profile.setMedicalHistory(requestDto.getMedicalHistory());

        // user name & email update optional
        User user = profile.getUser();
        if (StringUtils.hasText(requestDto.getName())) {
            user.setName(requestDto.getName());
        }
        if (StringUtils.hasText(requestDto.getEmail())
                && !requestDto.getEmail().equals(user.getEmail())) {

            userRepository.findByEmail(requestDto.getEmail()).ifPresent(u -> {
                throw new BadRequestException("Email already in use: " + requestDto.getEmail());
            });
            user.setEmail(requestDto.getEmail());
        }

        userRepository.save(user);
        patientProfileRepository.save(profile);

        return mapToResponseDto(profile);
    }

    @Override
    public List<PatientResponseDto> getAllPatients(String name) {
        List<PatientProfile> list = patientProfileRepository.findAll();
        // simple filter by name (in-memory)
        return list.stream()
                .filter(p -> {
                    if (!StringUtils.hasText(name)) {
                        return true;
                    }
                    return p.getUser().getName() != null &&
                            p.getUser().getName().toLowerCase().contains(name.toLowerCase());
                })
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    private PatientResponseDto mapToResponseDto(PatientProfile profile) {
        PatientResponseDto dto = new PatientResponseDto();
        dto.setId(profile.getId());
        dto.setUserId(profile.getUser().getId());
        dto.setName(profile.getUser().getName());
        dto.setEmail(profile.getUser().getEmail());
        dto.setAge(profile.getAge());
        dto.setGender(profile.getGender());
        dto.setContactNumber(profile.getContactNumber());
        dto.setAddress(profile.getAddress());
        dto.setMedicalHistory(profile.getMedicalHistory());
        return dto;
    }
}