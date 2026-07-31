package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.EmailDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingActivityDto {

  private List<DocumentDto> documents;

  private List<EmailDto> externalParticipants;

  private String fundRaisingName;

  private FundNameDto fundName;

  private Long id;

  private List<InvestorNameDto> investors;

  private List<EmailDto> internalParticipants;

  private AfricinvestEntityDto introducer;

  private Long introducedDate;

  private String notes;

  private List<AfricinvestEntityDto> relatedTo;

  private String subject;

  private ParameterDto type;

  public FundRaisingActivityDto() {
    this.documents = new ArrayList<DocumentDto>();
    this.externalParticipants = new ArrayList<EmailDto>();
    this.investors = new ArrayList<InvestorNameDto>();
    this.internalParticipants = new ArrayList<EmailDto>();
    this.relatedTo = new ArrayList<AfricinvestEntityDto>();
  }
}
