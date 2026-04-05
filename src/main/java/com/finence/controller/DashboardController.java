package com.finence.controller;

import com.finence.dto.ApiResponse;
import com.finence.dto.DashboardResponse;
import com.finence.dto.RecordResponse;
import com.finence.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * GET /api/dashboard/summary
     * Full dashboard — total income, expense, balance, category totals,
     * monthly trend, recent activity
     * Access: VIEWER + ANALYST + ADMIN
     */
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<ApiResponse<DashboardResponse>> getFullSummary() {
        DashboardResponse summary = dashboardService.getFullSummary();
        return ResponseEntity.ok(
                ApiResponse.success("Dashboard summary fetched successfully", summary)
        );
    }

    /**
     * GET /api/dashboard/balance
     * Quick balance overview — totalIncome, totalExpense, netBalance
     * Access: VIEWER + ANALYST + ADMIN
     */
    @GetMapping("/balance")
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Double>>> getBalance() {
        Map<String, Double> balance = dashboardService.getBalanceSummary();
        return ResponseEntity.ok(
                ApiResponse.success("Balance summary fetched successfully", balance)
        );
    }

    /**
     * GET /api/dashboard/by-category
     * Category-wise income and expense totals
     * Access: ANALYST + ADMIN
     */
    @GetMapping("/by-category")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Double>>> getCategoryTotals() {
        Map<String, Double> categoryTotals = dashboardService.getCategoryWiseTotals();
        return ResponseEntity.ok(
                ApiResponse.success("Category-wise totals fetched successfully", categoryTotals)
        );
    }

    /**
     * GET /api/dashboard/monthly-trend
     * Monthly income vs expense trend
     * Access: ANALYST + ADMIN
     */
    @GetMapping("/monthly-trend")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<DashboardResponse.MonthlyTrend>>> getMonthlyTrend() {
        List<DashboardResponse.MonthlyTrend> trends = dashboardService.getMonthlyTrends();
        return ResponseEntity.ok(
                ApiResponse.success("Monthly trends fetched successfully", trends)
        );
    }

    /**
     * GET /api/dashboard/recent-activity
     * Last 10 financial records
     * Access: ANALYST + ADMIN
     */
    @GetMapping("/recent-activity")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<RecordResponse>>> getRecentActivity() {
        List<RecordResponse> activity = dashboardService.getRecentActivity();
        return ResponseEntity.ok(
                ApiResponse.success("Recent activity fetched successfully", activity)
        );
    }
}