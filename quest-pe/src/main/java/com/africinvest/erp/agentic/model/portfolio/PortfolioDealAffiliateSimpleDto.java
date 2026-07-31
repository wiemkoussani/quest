package com.africinvest.erp.agentic.model.portfolio;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

/**
 * Simplified DTO for portfolio deal affiliates showing only essential fields:
 * Name, Hold (percentage), Activity, and Board Representatives.
 * Used for clean display in portfolio deal group legal structure queries.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioDealAffiliateSimpleDto {
    
    private String name;              // Affiliate company name
    private Double hold;              // Ownership percentage
    private String activity;          // Primary activity/business
    private List<String> boardRepresentatives;  // Names of board representatives
}
