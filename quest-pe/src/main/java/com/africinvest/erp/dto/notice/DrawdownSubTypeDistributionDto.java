package com.africinvest.erp.dto.notice;

import com.africinvest.erp.enumerations.AllocationTypeEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DrawdownSubTypeDistributionDto {

  private List<DrawdownSubTypeRecordDto> records;

  private Double amount;

  private List<DrawdownSubTypeRecordDto> previousRecords;

  private AllocationTypeEnum allocationtype;

  public DrawdownSubTypeDistributionDto() {
    this.records = new ArrayList<DrawdownSubTypeRecordDto>();
  }

}
