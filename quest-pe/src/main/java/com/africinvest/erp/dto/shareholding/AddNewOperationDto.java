package com.africinvest.erp.dto.shareholding;

import com.africinvest.erp.enumerations.ShareholdingEventTypeEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddNewOperationDto {

  private Date eventDate;

  private ShareholdingEventTypeEnum eventType;

  private ShareholderDto2 transferForm;

  private ShareholderDto2 transferTo;

  private Double transferSharesCount;

  private List<ShareholderDto2> stockShareholders;

  private List<ShareholderDto2> cashoutShareholders;

  private Double splitCoeff;

  private String label;

  private String description;

  private Double amount;

  private Double capitalStock;

  private Double conversionPrice;

  private List<ShareholderDto2> conversionShareholders;

  private List<ShareholderDto2> increaseShareholder;

  public AddNewOperationDto() {
    this.stockShareholders = new ArrayList<>();
    this.cashoutShareholders = new ArrayList<>();
    this.conversionShareholders = new ArrayList<>();
    this.increaseShareholder = new ArrayList<>();
  }
}
