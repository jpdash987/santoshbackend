package com.doctorportal.service;

import com.doctorportal.config.TenantContext;
import com.doctorportal.dto.AvailabilityDatesResponse;
import com.doctorportal.dto.ClinicAvailabilityDatesDto;
import com.doctorportal.entity.AvailabilityRule;
import com.doctorportal.entity.Clinic;
import com.doctorportal.entity.DoctorClinic;
import com.doctorportal.repository.AvailabilityRuleRepository;
import com.doctorportal.repository.ClinicRepository;
import com.doctorportal.repository.DoctorClinicRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AvailabilityService {

    private final AvailabilityRuleRepository ruleRepository;
    private final DoctorClinicRepository doctorClinicRepository;
    private final ClinicRepository clinicRepository;

    public AvailabilityService(AvailabilityRuleRepository ruleRepository,
                               DoctorClinicRepository doctorClinicRepository,
                               ClinicRepository clinicRepository) {
        this.ruleRepository = ruleRepository;
        this.doctorClinicRepository = doctorClinicRepository;
        this.clinicRepository = clinicRepository;
    }

    // Single clinic
    public AvailabilityDatesResponse getAvailableDates(UUID doctorClinicId, LocalDate from, LocalDate to) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) throw new IllegalStateException("Tenant not resolved");
        if (doctorClinicId == null || from == null || to == null)
            throw new IllegalArgumentException("doctorClinicId, from and to are required");
        if (to.isBefore(from)) throw new IllegalArgumentException("to must be on or after from");

        List<AvailabilityRule> rules =
                ruleRepository.findByTenantIdAndDoctorClinicIdAndIsActiveTrue(tenantId, doctorClinicId);

        List<LocalDate> dates = expandDatesForRules(rules, from, to);
        return new AvailabilityDatesResponse(doctorClinicId, from, to, dates);
    }

    // Location-scoped, grouped by clinic
    public List<ClinicAvailabilityDatesDto> getLocationClinicAvailability(UUID locationId,
                                                                          UUID doctorId,
                                                                          LocalDate from,
                                                                          LocalDate to) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) throw new IllegalStateException("Tenant not resolved");
        if (locationId == null || doctorId == null || from == null || to == null)
            throw new IllegalArgumentException("locationId, doctorId, from, to are required");
        if (to.isBefore(from)) throw new IllegalArgumentException("to must be on or after from");

        // All clinics under this location (tenant scoped)
        List<Clinic> clinicsAtLocation = clinicRepository.findByTenantIdAndLocationId(tenantId, locationId);
        if (clinicsAtLocation.isEmpty()) return Collections.emptyList();

        // DoctorClinic mappings for this doctor
        List<DoctorClinic> doctorMappings = doctorClinicRepository.findByDoctorIdAndTenantId(doctorId, tenantId);
        Map<UUID, DoctorClinic> mappingByClinicId = doctorMappings.stream()
                .collect(Collectors.toMap(DoctorClinic::getClinicId, dc -> dc));

        // Clinics at location where doctor practices
        List<Clinic> doctorClinicsHere = clinicsAtLocation.stream()
                .filter(c -> mappingByClinicId.containsKey(c.getId()))
                .toList();
        if (doctorClinicsHere.isEmpty()) return Collections.emptyList();

        // Collect doctorClinicIds
        List<UUID> doctorClinicIds = doctorClinicsHere.stream()
                .map(c -> mappingByClinicId.get(c.getId()).getId())
                .toList();

        // Fetch rules
        List<AvailabilityRule> allRules = ruleRepository.findByDoctorClinicIdInAndIsActiveTrue(doctorClinicIds);
        Map<UUID, List<AvailabilityRule>> rulesByDoctorClinicId = allRules.stream()
                .collect(Collectors.groupingBy(AvailabilityRule::getDoctorClinicId));

        List<ClinicAvailabilityDatesDto> response = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Clinic clinic : doctorClinicsHere) {
            DoctorClinic dc = mappingByClinicId.get(clinic.getId());
            List<AvailabilityRule> clinicRules = rulesByDoctorClinicId.getOrDefault(dc.getId(), List.of());
            List<LocalDate> expanded = expandDatesForRules(clinicRules, from, to);

            List<LocalDate> futureDates = expanded.stream()
                    .filter(d -> !d.isBefore(today))
                    .distinct()
                    .sorted()
                    .toList();

            List<ClinicAvailabilityDatesDto.DateWindow> windows = futureDates.stream()
                    .map(d -> new ClinicAvailabilityDatesDto.DateWindow(
                            d,
                            pickStartTime(clinicRules, d),
                            pickEndTime(clinicRules, d)
                    ))
                    .toList();

            response.add(new ClinicAvailabilityDatesDto(
                    clinic.getId(),
                    dc.getId(),
                    clinic.getName(),
                    windows
            ));
        }

        // Sort by earliest upcoming date first
        response.sort(Comparator.comparing(dto ->
                dto.getDates().isEmpty() ? LocalDate.MAX : dto.getDates().get(0).getDate()
        ));

        return response;
    }

    private LocalTime pickStartTime(List<AvailabilityRule> rules, LocalDate date) {
        return rules.stream()
                .filter(r -> matchesRule(r, date))
                .map(AvailabilityRule::getStartTime)
                .filter(Objects::nonNull)
                .sorted()
                .findFirst()
                .orElse(null);
    }

    private LocalTime pickEndTime(List<AvailabilityRule> rules, LocalDate date) {
        return rules.stream()
                .filter(r -> matchesRule(r, date))
                .map(AvailabilityRule::getEndTime)
                .filter(Objects::nonNull)
                .sorted()
                .reduce((first, second) -> second) // last
                .orElse(null);
    }

    private List<LocalDate> expandDatesForRules(List<AvailabilityRule> rules, LocalDate from, LocalDate to) {
        if (rules == null || rules.isEmpty()) return List.of();
        LocalDate today = LocalDate.now();
        List<LocalDate> out = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            if (d.isBefore(today)) continue;
            for (AvailabilityRule rule : rules) {
                if (matchesRule(rule, d)) {
                    out.add(d);
                    break;
                }
            }
        }
        return out.stream().distinct().sorted().collect(Collectors.toList());
    }

    private boolean matchesRule(AvailabilityRule rule, LocalDate date) {
        if (rule.getActive() == null || !rule.getActive()) return false;
        if (rule.getStartDate() != null && date.isBefore(rule.getStartDate())) return false;
        if (rule.getEndDate() != null && date.isAfter(rule.getEndDate())) return false;

        DayOfWeek dow = date.getDayOfWeek();
        if (rule.getDayOfWeek() == null || !rule.getDayOfWeek().equals(dow)) return false;

        return switch (rule.getRecurrenceType()) {
            case WEEKLY -> true;
            case MONTHLY_NTH -> rule.getNthInMonth() != null && isNthWeekdayOfMonth(date, rule.getNthInMonth());
            case MONTHLY_LAST -> isLastWeekdayOfMonth(date);
        };
    }

    private boolean isNthWeekdayOfMonth(LocalDate date, int nth) {
        if (nth <= 0) return false;
        LocalDate firstOfMonth = date.withDayOfMonth(1);
        DayOfWeek targetDow = date.getDayOfWeek();

        int adjust = targetDow.getValue() - firstOfMonth.getDayOfWeek().getValue();
        if (adjust < 0) adjust += 7;
        LocalDate firstDesired = firstOfMonth.plusDays(adjust);
        LocalDate nthDesired = firstDesired.plusWeeks(nth - 1);
        return date.equals(nthDesired);
    }

    private boolean isLastWeekdayOfMonth(LocalDate date) {
        DayOfWeek target = date.getDayOfWeek();
        LocalDate cursor = date.withDayOfMonth(date.lengthOfMonth());
        while (!cursor.getDayOfWeek().equals(target)) {
            cursor = cursor.minusDays(1);
        }
        return date.equals(cursor);
    }
}