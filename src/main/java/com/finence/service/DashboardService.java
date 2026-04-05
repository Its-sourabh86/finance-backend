package com.finence.service;

import com.finence.dto.DashboardResponse;
import com.finence.dto.RecordResponse;
import com.finence.model.RecordType;
import com.finence.repository.FinancialRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private FinancialRecordRepository recordRepository;

    // ── Full Dashboard Summary ──────────────────────────────────────────────────
    public DashboardResponse getFullSummary() {
        Double totalIncome  = getTotalIncome();
        Double totalExpense = getTotalExpense();
        Double netBalance   = totalIncome - totalExpense;

        return DashboardResponse.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netBalance(netBalance)
                .categoryWiseTotals(getCategoryWiseTotals())
                .monthlyTrends(getMonthlyTrends())
                .recentActivity(getRecentActivity())
                .build();
    }

    // ── Total Income ───────────────────────────────────────────────────────────
    public Double getTotalIncome() {
        Double result = recordRepository.getTotalIncome();
        return result != null ? result : 0.0;
    }

    // ── Total Expense ──────────────────────────────────────────────────────────
    public Double getTotalExpense() {
        Double result = recordRepository.getTotalExpense();
        return result != null ? result : 0.0;
    }

    // ── Net Balance ────────────────────────────────────────────────────────────
    public Map<String, Double> getBalanceSummary() {
        double income  = getTotalIncome();
        double expense = getTotalExpense();

        Map<String, Double> summary = new LinkedHashMap<>();
        summary.put("totalIncome",  income);
        summary.put("totalExpense", expense);
        summary.put("netBalance",   income - expense);
        return summary;
    }

    // ── Category-wise Totals ───────────────────────────────────────────────────
    public Map<String, Double> getCategoryWiseTotals() {
        List<Object[]> rows = recordRepository.getCategoryWiseTotals();
        Map<String, Double> result = new LinkedHashMap<>();

        for (Object[] row : rows) {
            String category = (String) row[0];
            RecordType type = (RecordType) row[1];
            Double total    = ((Number) row[2]).doubleValue();

            // Key = "Salary (INCOME)" or "Rent (EXPENSE)"
            String key = category + " (" + type.name() + ")";
            result.put(key, total);
        }

        return result;
    }

    // ── Monthly Trends ─────────────────────────────────────────────────────────
    public List<DashboardResponse.MonthlyTrend> getMonthlyTrends() {
        List<Object[]> rows = recordRepository.getMonthlyTrend();

        // Group by year+month
        Map<String, DashboardResponse.MonthlyTrend> trendMap = new LinkedHashMap<>();

        for (Object[] row : rows) {
            int year       = ((Number) row[0]).intValue();
            int month      = ((Number) row[1]).intValue();
            RecordType type = (RecordType) row[2];
            double total   = ((Number) row[3]).doubleValue();

            String key = year + "-" + String.format("%02d", month);

            trendMap.computeIfAbsent(key, k -> DashboardResponse.MonthlyTrend.builder()
                    .year(year)
                    .month(month)
                    .monthName(Month.of(month).name())
                    .income(0.0)
                    .expense(0.0)
                    .net(0.0)
                    .build());

            DashboardResponse.MonthlyTrend trend = trendMap.get(key);

            if (type == RecordType.INCOME) {
                trend.setIncome(total);
            } else {
                trend.setExpense(total);
            }
            trend.setNet(trend.getIncome() - trend.getExpense());
        }

        return new ArrayList<>(trendMap.values());
    }

    // ── Recent Activity ────────────────────────────────────────────────────────
    public List<RecordResponse> getRecentActivity() {
        return recordRepository.getRecentActivity()
                .stream()
                .map(RecordResponse::from)
                .collect(Collectors.toList());
    }
}
