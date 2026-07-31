package com.africinvest.erp.dto.shareholding;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholderDto {

  private Long date;

  private Double hold;

  private Double expected;

  private Long id;

  private Long sharesCount;

  private AfricinvestEntityDto shareholder;

  private ParameterDto type;

  private String comment;

  private List<ShareholderDto> subSpvShareholders = new ArrayList<ShareholderDto>();

  private Double totalSubShareholdersSharesCount;

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();

  private SubmittedFormDto submittedForm;

  private boolean voteRight;

  private Long voteRightNumber;

}
