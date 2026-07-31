package com.africinvest.erp.dto.company;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Address information for a company including street, city, state, zip code, and country.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyAgentAddressInfo {
    private String street;
    private String city;
    private String state;
    private String zip;
    private String country;
}
