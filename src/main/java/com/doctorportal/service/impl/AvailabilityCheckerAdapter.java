package com.doctorportal.service.impl;

import com.doctorportal.service.AvailabilityChecker;
import com.doctorportal.service.AvailabilityService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Adapter that reuses AvailabilityService's existing expansion logic
 * to validate a single date.
 */
@Service
public class AvailabilityCheckerAdapter implements AvailabilityChecker {

    private final AvailabilityService availabilityService;

    public AvailabilityCheckerAdapter(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @Override
    public boolean isDateAvailable(UUID doctorClinicId, LocalDate date) {
        if (doctorClinicId == null || date == null) return false;
        // Query with from=date, to=date; AvailabilityService will return at most this one date.
        var response = availabilityService.getAvailableDates(doctorClinicId, date, date);
        // Defensive: response.getDates() must contain the date exactly.
        return response.getEnabledDates() != null && response.getEnabledDates().contains(date);
    }
}