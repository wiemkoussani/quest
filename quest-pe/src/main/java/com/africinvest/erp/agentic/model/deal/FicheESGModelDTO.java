package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter

public class FicheESGModelDTO {
    private Date investmentDate;
    private Date actionPlanDate;
    private String actionPlanStatus;
    private String scoringAtEntry;
    private String currentScoring;
    private String gradeAtEntry;
    private String currentGrade;
    private String environmentalRisk;
    private String socialRisk;
    private String governanceRisk;
    private String impactThesis;
    private String companyName;
    private String country;
    private String environmentalCategory;
    private Double investmentAmount;
    private List<String> sectors;
}
