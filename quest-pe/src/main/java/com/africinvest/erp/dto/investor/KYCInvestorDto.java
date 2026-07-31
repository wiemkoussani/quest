package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KYCInvestorDto {

  List<BenificialOwnerDto> benificialOwners;

  private String crsStatus;

  private String comment;

  private List<DocumentDto> documents;

  private String fatcaStatus;

  private Long id;

  private ParameterDto kycRisk;

  private SubmittedFormDto submittedForm;

  public KYCInvestorDto() {
    this.benificialOwners = new ArrayList<BenificialOwnerDto>();
    this.documents = new ArrayList<DocumentDto>();
  }
}
