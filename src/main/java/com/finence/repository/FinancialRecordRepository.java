package com.finence.repository;

import com.finence.model.FinancialRecord;
import com.finence.model.RecordType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
 
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
 
@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {
 
    // Find all non-deleted records
    List<FinancialRecord> findByDeletedFalse();
 
    // Find by ID and not deleted
    Optional<FinancialRecord> findByIdAndDeletedFalse(Long id);
 
    // Filter by type
    List<FinancialRecord> findByTypeAndDeletedFalse(RecordType type);
 
    // Filter by category
    List<FinancialRecord> findByCategoryIgnoreCaseAndDeletedFalse(String category);
 
    // Filter by date range
    List<FinancialRecord> findByDateBetweenAndDeletedFalse(LocalDate startDate, LocalDate endDate);
 
    // Filter by type and category
    List<FinancialRecord> findByTypeAndCategoryIgnoreCaseAndDeletedFalse(RecordType type, String category);
 
    // Dashboard: Total income
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = 'INCOME' AND r.deleted = false")
    Double getTotalIncome();
 
    // Dashboard: Total expense
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = 'EXPENSE' AND r.deleted = false")
    Double getTotalExpense();
 
    // Dashboard: Category wise totals
    @Query("SELECT r.category, r.type, SUM(r.amount) FROM FinancialRecord r WHERE r.deleted = false GROUP BY r.category, r.type")
    List<Object[]> getCategoryWiseTotals();
 
    // Dashboard: Monthly trend
    @Query("SELECT YEAR(r.date), MONTH(r.date), r.type, SUM(r.amount) FROM FinancialRecord r WHERE r.deleted = false GROUP BY YEAR(r.date), MONTH(r.date), r.type ORDER BY YEAR(r.date), MONTH(r.date)")
    List<Object[]> getMonthlyTrend();
 
    // Recent activity (last 10 records)
    @Query("SELECT r FROM FinancialRecord r WHERE r.deleted = false ORDER BY r.createdAt DESC LIMIT 10")
    List<FinancialRecord> getRecentActivity();
 
    // Filter with optional params
    @Query("SELECT r FROM FinancialRecord r WHERE r.deleted = false " +
           "AND (:type IS NULL OR r.type = :type) " +
           "AND (:category IS NULL OR LOWER(r.category) = LOWER(:category)) " +
           "AND (:startDate IS NULL OR r.date >= :startDate) " +
           "AND (:endDate IS NULL OR r.date <= :endDate)")
    List<FinancialRecord> filterRecords(
            @Param("type") RecordType type,
            @Param("category") String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
