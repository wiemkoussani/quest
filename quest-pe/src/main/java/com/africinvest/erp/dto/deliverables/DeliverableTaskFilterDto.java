package com.africinvest.erp.dto.deliverables;


import com.africinvest.erp.dto.deal.DealNameDto;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverableTaskFilterDto {

  private List<DealNameDto> dealName;

  private Date sendDate;

}
