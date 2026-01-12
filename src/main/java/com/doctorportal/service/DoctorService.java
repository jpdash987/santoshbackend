package com.doctorportal.service;

import com.doctorportal.config.TenantContext;
import com.doctorportal.dto.ClinicDto;
import com.doctorportal.dto.DoctorAppointmentDto;
import com.doctorportal.dto.LocationResponseDto;
import com.doctorportal.entity.Appointment;
import com.doctorportal.entity.Clinic;
import com.doctorportal.entity.Location;
import com.doctorportal.entity.User;
import com.doctorportal.repository.AppointmentRepository;
import com.doctorportal.repository.ClinicRepository;
import com.doctorportal.repository.LocationRepository;
import com.doctorportal.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class DoctorService {

    private final LocationRepository locationRepository;
    private final ClinicRepository clinicRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;

    public DoctorService(LocationRepository locationRepository,
                         ClinicRepository clinicRepository,
                         UserRepository userRepository, AppointmentRepository appointmentRepository) {
        this.locationRepository = locationRepository;
        this.clinicRepository = clinicRepository;
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public List<LocationResponseDto> getMyLocations() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("No tenant in context");
        }

        UUID doctorId = resolveCurrentDoctorId();
        List<Location> locations = locationRepository.findLocationsForDoctor(tenantId, doctorId);

        return locations.stream()
                .map(l -> new LocationResponseDto(
                        l.getId(),
                        l.getName(),
                        l.getAddress(),
                        l.getCity(),
                        l.getState()
                ))
                .toList();
    }

    public List<ClinicDto> getMyClinics(UUID locationId) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("No tenant in context");
        }

        UUID doctorId = resolveCurrentDoctorId();
        List<Clinic> clinics = clinicRepository.findClinicsForDoctor(tenantId, doctorId, locationId);

        return clinics.stream()
                .map(c -> {
                    ClinicDto dto = new ClinicDto();
                    dto.setName(c.getName());
                    dto.setAddress(c.getAddress());
                    return dto;
                })
                .toList();
    }

    // Inline doctor identity resolution (replaces CurrentDoctorService)
    private UUID resolveCurrentDoctorId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("No authenticated user");
        }

        Object principal = auth.getPrincipal();
        String login;
        if (principal instanceof org.springframework.security.core.userdetails.User springUser) {
            login = springUser.getUsername();  // mobile or username
        } else if (principal instanceof String s) {
            login = s;
        } else {
            throw new IllegalStateException("Unsupported principal type: " + principal.getClass().getName());
        }

        User user = userRepository.findFirstByMobile(login)
                .or(() -> userRepository.findFirstByUsername(login))
                .orElseThrow(() -> new IllegalStateException("User row not found for login: " + login));

        if (!"DOCTOR".equalsIgnoreCase(user.getRole())) {
            throw new IllegalStateException("Current user is not a doctor");
        }

        return user.getId();
    }

    // 1. Today's appointments
    public List<DoctorAppointmentDto> getTodaysAppointments() {
        UUID tenantId = requireTenant();
        UUID doctorId = resolveCurrentDoctorId();
        LocalDate today = LocalDate.now();
        List<Appointment> list = appointmentRepository
                .findByTenantIdAndDoctorIdAndAppointmentDate(tenantId, doctorId, today);
        return toDoctorAppointmentDtos(list);
    }
    // 2. Filtered search
    public List<DoctorAppointmentDto> searchAppointments(String district,
                                                         String clinicName,
                                                         LocalDate date) {
        UUID tenantId = requireTenant();
        UUID doctorId = resolveCurrentDoctorId();
        LocalDate effectiveDate = (date != null ? date : LocalDate.now());
        List<Appointment> list = appointmentRepository
                .searchDoctorAppointments(tenantId, doctorId, effectiveDate, district, clinicName);
        return toDoctorAppointmentDtos(list);
    }

    private List<DoctorAppointmentDto> toDoctorAppointmentDtos(List<Appointment> appointments) {
        return appointments.stream().map(a -> {
            DoctorAppointmentDto dto = new DoctorAppointmentDto();
            dto.setAppointmentId(a.getId());
            dto.setDate(a.getAppointmentDate());
            dto.setStartTime(a.getStartTime());
            dto.setEndTime(a.getEndTime());
            dto.setStatus(a.getStatus());
            dto.setVisitType(a.getVisitType());
            dto.setClinicId(a.getClinicId());

            // Clinic name
            Clinic clinic = clinicRepository.findById(a.getClinicId()).orElse(null);
            if (clinic != null) {
                dto.setClinicName(clinic.getName());
            }

            // Patient
            User patient = userRepository.findById(a.getPatientUserId()).orElse(null);
            if (patient != null) {
                dto.setPatientUserId(patient.getId());
                dto.setPatientName(patient.getName());
                dto.setPatientMobile(patient.getMobile());
                dto.setPatientDistrict(patient.getDistrict());
                dto.setPatientCity(patient.getCity());
                dto.setPatientState(patient.getState());
                dto.setPatientGender(patient.getGender());
            }
            return dto;
        }).toList();
    }

    private UUID requireTenant() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) throw new IllegalStateException("No tenant in context");
        return tenantId;
    }

}