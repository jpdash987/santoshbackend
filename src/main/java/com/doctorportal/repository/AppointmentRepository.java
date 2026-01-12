package com.doctorportal.repository;

import com.doctorportal.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    Optional<Appointment> findFirstByTenantIdAndDoctorIdAndClinicIdAndPatientUserIdAndAppointmentDateAndStartTime(
            UUID tenantId, UUID doctorId, UUID clinicId, UUID patientUserId, LocalDate appointmentDate, LocalTime startTime
    );
    // 3. Patient appointments over a range (optional future use)
    List<Appointment> findByTenantIdAndPatientUserIdAndAppointmentDateBetween(
            UUID tenantId,
            UUID patientUserId,
            LocalDate from,
            LocalDate to
    );

    List<Appointment> findByTenantIdAndDoctorIdAndAppointmentDate(UUID tenantId, UUID doctorId, LocalDate appointmentDate);

    @Query("""
        select a from Appointment a
          join User p on p.id = a.patientUserId and p.tenantId = a.tenantId
          join Clinic c on c.id = a.clinicId and c.tenantId = a.tenantId
        where a.tenantId = :tenantId
          and a.doctorId = :doctorId
          and (:date is null or a.appointmentDate = :date)
          and (:district is null or p.district = :district)
          and (:clinicName is null or lower(c.name) like lower(concat('%', :clinicName, '%')))
        order by a.appointmentDate desc, a.startTime asc
        """)
    List<Appointment> searchDoctorAppointments(UUID tenantId,
                                               UUID doctorId,
                                               LocalDate date,
                                               String district,
                                               String clinicName);
}


