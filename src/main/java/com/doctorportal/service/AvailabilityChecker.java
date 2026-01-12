package com.doctorportal.service;

import java.time.LocalDate;
import java.util.UUID;

public interface AvailabilityChecker {
    boolean isDateAvailable(UUID doctorClinicId, LocalDate date);
}