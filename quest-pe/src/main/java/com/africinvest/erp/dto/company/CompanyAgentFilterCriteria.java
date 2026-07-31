package com.africinvest.erp.dto.company;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * Filter criteria for searching companies by various attributes.
 * Multi-value filters (status, sector, owner, category) use Lists for AND logic.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyAgentFilterCriteria {
    private String name;
    private String shortName;
    private List<String> statuses;          // Changed from single status to list
    private List<String> sectors;           // Changed from single sector to list
    private List<String> owners;            // Changed from single owner to list
    private String country;
    private List<String> categories;        // Changed from single category to list
    private List<String> countries;         // New: a list of country names for the unified search
    private List<String> offices;           // New: a list of office names for the unified search
    private List<String> linkedEntities;    // New: a list of linked entity names for the unified search
}
