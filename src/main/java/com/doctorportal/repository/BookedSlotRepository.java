package com.doctorportal.repository;

import com.doctorportal.entity.BookedSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BookedSlotRepository extends JpaRepository<BookedSlot, UUID> {
}