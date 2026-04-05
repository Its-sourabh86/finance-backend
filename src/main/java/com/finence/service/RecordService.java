package com.finence.service;

import com.finence.dto.RecordRequest;
import com.finence.dto.RecordResponse;
import com.finence.exception.BadRequestException;
import com.finence.exception.ResourceNotFoundException;
import com.finence.model.FinancialRecord;
import com.finence.model.RecordType;
import com.finence.model.User;
import com.finence.repository.FinancialRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecordService {

    @Autowired
    private FinancialRecordRepository recordRepository;

    @Autowired
    private UserService userService;

    // ── Create Record (Admin only) ──────────────────────────────────────────────
    public RecordResponse createRecord(RecordRequest request, String username) {
        User currentUser = userService.getUserByUsername(username);

        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory().trim())
                .date(request.getDate())
                .notes(request.getNotes())
                .createdBy(currentUser)
                .build();

        return RecordResponse.from(recordRepository.save(record));
    }

    // ── Get All Records with optional filters (Analyst + Admin) ────────────────
    public List<RecordResponse> getRecords(RecordType type, String category,
                                           LocalDate startDate, LocalDate endDate) {

        // Validate date range
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BadRequestException("startDate cannot be after endDate");
        }

        return recordRepository.filterRecords(type, category, startDate, endDate)
                .stream()
                .map(RecordResponse::from)
                .collect(Collectors.toList());
    }

    // ── Get Record by ID (Analyst + Admin) ─────────────────────────────────────
    public RecordResponse getRecordById(Long id) {
        FinancialRecord record = recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Financial record not found with id: " + id
                ));
        return RecordResponse.from(record);
    }

    // ── Update Record (Admin only) ──────────────────────────────────────────────
    public RecordResponse updateRecord(Long id, RecordRequest request) {
        FinancialRecord record = recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Financial record not found with id: " + id
                ));

        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory().trim());
        record.setDate(request.getDate());
        record.setNotes(request.getNotes());
        record.setUpdatedAt(LocalDateTime.now());

        return RecordResponse.from(recordRepository.save(record));
    }

    // ── Soft Delete Record (Admin only) ────────────────────────────────────────
    public void deleteRecord(Long id) {
        FinancialRecord record = recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Financial record not found with id: " + id
                ));

        record.setDeleted(true);
        record.setUpdatedAt(LocalDateTime.now());
        recordRepository.save(record);
    }
}
