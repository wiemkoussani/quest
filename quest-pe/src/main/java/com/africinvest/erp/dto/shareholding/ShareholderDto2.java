package com.africinvest.erp.dto.shareholding;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholderDto2 {

  private Long id;

  private AfricinvestEntityDto shareholderInfo;

  private Double sharesCount;

  private Double sharesPercentage;

  private Date date;

  private String comment;

  private List<IndirectRecordsByEventDto> indirectRecordsByEventDto;

  private List<ShareholderDto2> indirectShareholdersList;


  public ShareholderDto2() {
    this.indirectRecordsByEventDto = new ArrayList<>();
    this.indirectShareholdersList = new ArrayList<>();
  }
}
