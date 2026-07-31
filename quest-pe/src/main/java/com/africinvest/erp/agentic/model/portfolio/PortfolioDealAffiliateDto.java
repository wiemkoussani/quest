package com.africinvest.erp.agentic.model.portfolio;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Rich DTO for portfolio deal affiliates with comprehensive group legal structure details.
 * Includes jurisdiction, legal form, entity type, and affiliate relationships.
 */
@Getter
@Setter
public class PortfolioDealAffiliateDto {
    
    
    private Long id;
    

    private String affiliateName;
    

    private String entityType;

    private String entitySubType;
    

    private String legalForm;

    private List<String> countriesOfOperation = new ArrayList<>();

    private String jurisdiction;

    private String incorporationDate;

    private String businessActivity;
    

    private String businessDescription;


    private Double holdingPercentage;
    

    private List<AfricinvestEntityDto> boardRepresentatives = new ArrayList<>();
    
    public PortfolioDealAffiliateDto() {
    }
    
    public PortfolioDealAffiliateDto(Long id, String affiliateName, String entityType, 
                                     String legalForm, String jurisdiction) {
        this.id = id;
        this.affiliateName = affiliateName;
        this.entityType = entityType;
        this.legalForm = legalForm;
        this.jurisdiction = jurisdiction;
    }
}
