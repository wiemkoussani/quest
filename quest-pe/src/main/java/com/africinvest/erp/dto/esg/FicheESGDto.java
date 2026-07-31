package com.africinvest.erp.dto.esg;

import com.africinvest.erp.dto.commons.EnhancementDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.IncidentDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FicheESGDto {

  public RiskLevelsDto riskLevels;
  private APSDto aps;
  private APSValuationDto apsValuation;
  private ASDGDto asdg;
  private Date actionPlanDate;
  private List<ContactNameDto> contacts;
  private List<CertificationDto> certifications;
  private List<EnhancementDto> enhancements;
  private Long id;
  private String dropboxLink;
  private List<IncidentDto> incidents;
  private Date investmentDate;
  private Double kmFromCapital;
  private String posInFund;
  private List<RiskRatingDto> riskRatings;
  private List<DocumentDto> documents;
  private String towns;
  private Integer numberOfSites;
  private List<SiteLocationDto> sitesLocation;
  private String otherPrimaryMarket;
  private List<VisitDto> visitHistory;
  private String developmentImpactStory;
  private ParameterDto eAndgCategory;
  private ParameterDto scoringAtEntry;
  private ParameterDto currentScoring;
  private String scoringAtEntryCustom;
  private String currentScoringCustom;
  private ParameterDto gradeAtEntry;
  private ParameterDto currentGrade;
  private ParameterDto actionPlanStatus;
  private SubmittedFormDto submittedForm;

  public FicheESGDto() {
    this.contacts = new ArrayList<ContactNameDto>();
    this.enhancements = new ArrayList<EnhancementDto>();
    this.incidents = new ArrayList<IncidentDto>();
    this.riskRatings = new ArrayList<RiskRatingDto>();
    this.visitHistory = new ArrayList<VisitDto>();
    this.documents = new ArrayList<DocumentDto>();
    this.sitesLocation = new ArrayList<SiteLocationDto>();
    this.certifications = new ArrayList<>();
  }
}
