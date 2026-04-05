package com.finence.controller;

import com.finence.dto.ApiResponse;
import com.finence.dto.RecordRequest;
import com.finence.dto.RecordResponse;
import com.finence.model.RecordType;
import com.finence.service.RecordService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/records")
public class RecordController {

    @Autowired
    private RecordService recordService;

    /**
     * POST /api/records
     * Create a financial record — ADMIN only
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RecordResponse>> createRecord(
            @Valid @RequestBody RecordRequest request,
            Authentication authentication) {

        RecordResponse record = recordService.createRecord(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Record created successfully", record));
    }

    /**
     * GET /api/records
     * Get all records with optional filters — ANALYST + ADMIN
     *
     * Query params (all optional):
     *   ?type=INCOME or EXPENSE
     *   ?category=Salary
     *   ?startDate=2026-01-01
     *   ?endDate=2026-03-31
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<RecordResponse>>> getRecords(
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<RecordResponse> records = recordService.getRecords(type, category, startDate, endDate);
        return ResponseEntity.ok(
                ApiResponse.success("Records fetched successfully", records)
        );
    }

    /**
     * GET /api/records/{id}
     * Get a single record by ID — ANALYST + ADMIN
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<ApiResponse<RecordResponse>> getRecordById(@PathVariable Long id) {
        RecordResponse record = recordService.getRecordById(id);
        return ResponseEntity.ok(
                ApiResponse.success("Record fetched successfully", record)
        );
    }

    /**
     * PUT /api/records/{id}
     * Update a record — ADMIN only
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RecordResponse>> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody RecordRequest request) {

        RecordResponse updated = recordService.updateRecord(id, request);
        return ResponseEntity.ok(
                ApiResponse.success("Record updated successfully", updated)
        );
    }

    /**
     * DELETE /api/records/{id}
     * Soft delete a record — ADMIN only
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> deleteRecord(@PathVariable Long id) {
        recordService.deleteRecord(id);
        return ResponseEntity.ok(
                ApiResponse.success("Record deleted successfully")
        );
    }
}