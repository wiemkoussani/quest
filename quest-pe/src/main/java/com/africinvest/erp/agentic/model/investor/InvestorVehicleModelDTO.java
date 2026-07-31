package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter@Setter

public class InvestorVehicleModelDTO {
    private String name;
    private String type;
    private String parentInvestor;
    private List<String> owners;

    // Address fields
    private String address;
    private String city;
    private String state;
    private String country;
}
