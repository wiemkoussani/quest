package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReachedStepIncludeDocumentDto {

  private Long stepId;

  private String stepName;

  private String state;

  private List<ReachedArtifactIncludeDocumentDto> reachedArtifactList;

  private DealDetailsDto dealDetails;

  private CompanyDetailsDto companyDetails;
  private ProcessOnGoingRequestDto onGoingRequest;

  private String comment;
  private int rank;
  private String assigneeName;
  private Date submissionDate;

  private String validatorName;

  private Date validationDate;

  public ReachedStepIncludeDocumentDto() {
    this.reachedArtifactList = new ArrayList<>();
  }

}
