package com.africinvest.erp.dto.shareholding;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholdingEventHeaderDto {

  private Long id;

  private AfricinvestEntityDto transferFrom;

  private AfricinvestEntityDto transferTo;

  private Double transferAmount;

  private Double splitCoefficient;

  private Double conversionPrice;

  private Double sharesIssued;

  private List<ShareholdingSimpleParameterDto> shareholdingSimpleParameters;

  private List<ShareholdingCapitalIncreaseParameterDto> shareholdingCapitalIncreaseParameters;

  public ShareholdingEventHeaderDto() {
    this.shareholdingCapitalIncreaseParameters = new ArrayList<>();
    this.shareholdingSimpleParameters = new ArrayList<>();
  }

}
