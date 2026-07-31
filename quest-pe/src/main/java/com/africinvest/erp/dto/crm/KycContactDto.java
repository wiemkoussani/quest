package com.africinvest.erp.dto.crm;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.enumerations.FatcaStatusEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KycContactDto {


  private Long id;
  private String pepDescription;

  private Boolean pep;

  private Boolean haveReputationIssues;

  private String issuesDescription;


  private FatcaStatusEnum fatcaStatusType;


  private String fatcaDescription;

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();

  private Long contact;

  private SubmittedFormDto submittedForm;
}
