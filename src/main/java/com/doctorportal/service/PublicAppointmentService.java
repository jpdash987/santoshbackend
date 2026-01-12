package com.doctorportal.service;

import com.doctorportal.config.TenantContext;
import com.doctorportal.dto.AppointmentRequestDto;
import com.doctorportal.dto.AppointmentResponseDto;
import com.doctorportal.dto.ClinicPublicDto;
import com.doctorportal.dto.PatientLookupResponse;
import com.doctorportal.entity.Appointment;
import com.doctorportal.entity.Clinic;
import com.doctorportal.entity.DoctorClinic;
import com.doctorportal.entity.User;
import com.doctorportal.repository.AppointmentRepository;
import com.doctorportal.repository.ClinicRepository;
import com.doctorportal.repository.DoctorClinicRepository;
import com.doctorportal.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PublicAppointmentService {

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final AvailabilityChecker availabilityChecker;
    private final ClinicRepository clinicRepository;
    private final DoctorClinicRepository doctorClinicRepository;

    public PublicAppointmentService(UserRepository userRepository,
                                    AppointmentRepository appointmentRepository,
                                    AvailabilityChecker availabilityChecker,
                                    ClinicRepository clinicRepository,
                                    DoctorClinicRepository doctorClinicRepository) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.availabilityChecker = availabilityChecker;
        this.clinicRepository = clinicRepository;
        this.doctorClinicRepository = doctorClinicRepository;
    }

    /* ========== Patient Lookup (prefill) ========== */
    @Transactional(readOnly = true)
    public PatientLookupResponse lookupByMobile(String mobile) {
        UUID tenantId = requireTenant();
        var existing = userRepository.findFirstByTenantIdAndMobile(tenantId, mobile);

        PatientLookupResponse res = new PatientLookupResponse();
        if (existing.isPresent()) {
            User u = existing.get();
            res.setExists(true);
            res.setUserId(u.getId());
            res.setName(u.getName());
            res.setMobile(u.getMobile());
            res.setEmail(u.getEmail());
            res.setGender(u.getGender());
            res.setState(u.getState());
            res.setDistrict(u.getDistrict());
            res.setCity(u.getCity());
            res.setDateOfBirth(u.getDateOfBirth());
        } else {
            res.setExists(false);
        }
        return res;
    }

    /* ========== Book Appointment ========== */
    @Transactional
    public AppointmentResponseDto book(AppointmentRequestDto req) {
        UUID tenantId = requireTenant();

        if (req.getDoctorId() == null || req.getClinicId() == null || req.getDate() == null) {
            throw new IllegalArgumentException("doctorId, clinicId, and date are required");
        }
        if (req.getMobile() == null || req.getMobile().isBlank()) {
            throw new IllegalArgumentException("mobile is required");
        }

        // Availability check only if doctorClinicId provided
        if (req.getDoctorClinicId() != null &&
                !availabilityChecker.isDateAvailable(req.getDoctorClinicId(), req.getDate())) {
            throw new IllegalStateException("Selected date is not available");
        }

        // Find or create patient
        User patient = userRepository.findFirstByTenantIdAndMobile(tenantId, req.getMobile())
                .orElseGet(() -> {
                    User u = new User();
                    u.setTenantId(tenantId);
                    u.setMobile(req.getMobile());
                    u.setRole("PATIENT");
                    return u;
                });

        // Update patient profile fields
        if (req.getName() != null) patient.setName(req.getName());
        if (req.getEmail() != null) patient.setEmail(req.getEmail());
        if (req.getGender() != null) patient.setGender(req.getGender());
        if (req.getState() != null) patient.setState(req.getState());
        if (req.getDistrict() != null) patient.setDistrict(req.getDistrict());
        if (req.getCity() != null) patient.setCity(req.getCity());
        if (req.getDateOfBirth() != null) patient.setDateOfBirth(req.getDateOfBirth());
        patient = userRepository.save(patient);

        LocalTime start = req.getStartTime() != null ? req.getStartTime() : LocalTime.of(9, 0);
        LocalTime end   = req.getEndTime()   != null ? req.getEndTime()   : LocalTime.of(16, 0);

        var duplicate = appointmentRepository
                .findFirstByTenantIdAndDoctorIdAndClinicIdAndPatientUserIdAndAppointmentDateAndStartTime(
                        tenantId, req.getDoctorId(), req.getClinicId(), patient.getId(), req.getDate(), start
                );
        if (duplicate.isPresent()) {
            throw new IllegalStateException("Duplicate appointment exists");
        }

        Appointment appt = new Appointment();
        appt.setTenantId(tenantId);
        appt.setDoctorId(req.getDoctorId());
        appt.setClinicId(req.getClinicId());
        appt.setPatientUserId(patient.getId());
        appt.setAppointmentDate(req.getDate());
        appt.setStartTime(start);
        appt.setEndTime(end);
        appt.setVisitType(req.getVisitType() != null ? req.getVisitType() : "NEW");
        appt.setStatus("BOOKED");
        appt.setSource("WEBSITE");
        appt.setNotes(req.getNotes());

        appt = appointmentRepository.save(appt);

        AppointmentResponseDto res = new AppointmentResponseDto();
        res.setAppointmentId(appt.getId());
        res.setDoctorId(appt.getDoctorId());
        res.setClinicId(appt.getClinicId());
        res.setPatientUserId(appt.getPatientUserId());
        res.setDate(appt.getAppointmentDate());
        res.setStartTime(appt.getStartTime());
        res.setEndTime(appt.getEndTime());
        res.setVisitType(appt.getVisitType());
        res.setStatus(appt.getStatus());
        return res;
    }

    /* ========== Clinics for Public Booking ========== */
    @Transactional(readOnly = true)
    public List<ClinicPublicDto> getClinics() {
        UUID tenantId = requireTenant();

        // Fetch join to avoid LazyInitializationException (requires repository method)
        List<Clinic> clinics = clinicRepository.findByTenantIdWithLocation(tenantId);
        List<ClinicPublicDto> out = new ArrayList<>(clinics.size());

        for (Clinic c : clinics) {
            String locationLabel = resolveLocationLabel(c);

            UUID docId = null;
            UUID docClinicId = null;
            Optional<DoctorClinic> mapping = doctorClinicRepository
                    .findFirstByTenantIdAndClinicIdOrderByCreatedAtAsc(tenantId, c.getId());
            if (mapping.isPresent()) {
                docId = mapping.get().getDoctorId();
                docClinicId = mapping.get().getId();
            }

            out.add(new ClinicPublicDto(
                    c.getId(),
                    c.getName(),
                    locationLabel,
                    "",       // scheduleLabel placeholder
                    docId,
                    docClinicId
            ));
        }
        return out;
    }

    /* ========== Helpers ========== */
    private UUID requireTenant() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) throw new IllegalStateException("No tenant in context");
        return tenantId;
    }

    private String resolveLocationLabel(Clinic c) {
        // Prefer Location.name (if association exists and loaded)
        if (c.getLocation() != null) {
            String name = c.getLocation().getName();
            if (name != null && !name.isBlank()) return name;
            String city = c.getLocation().getCity();
            if (city != null && !city.isBlank()) return city;
        }
        // Fallback to clinic.address
        if (c.getAddress() != null && !c.getAddress().isBlank()) return c.getAddress();
        return "Unknown";
    }
}