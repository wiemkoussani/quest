package com.africinvest.erp.agentic.model.fundRaising;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FundRaisingModelDTO {

    // Fund
    private String fundName;

    // Investor
    private String investorName;
    private AfricinvestEntityEnumType investorEntityType;

    // Investor Vehicle
    private String investorVehicleName;

    // FundRaising core fields
    private Double amount;
    private Double low;
    private Double high;
    private String approach;
    private Date creationDate;

    // Parameters (mapped from Parameter entity)
    private String fundRaisingStatus;
    private String temperature;

    // Internal leads (source users)
    private List<String> internalLeads;

    // Next action (first upcoming action name if any)
    private String nextAction;

    private List<String> placementAgent;
}
