package com.sii.gymapp.dto;

import java.math.BigDecimal;

public record GymRevenueResponse(String gymName, String currency, BigDecimal totalMonthlyRevenue) {
}