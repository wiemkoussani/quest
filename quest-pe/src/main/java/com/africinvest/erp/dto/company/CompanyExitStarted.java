package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.deal.DealNameDto;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyExitStarted {

  private Date dateStartProcess;

  private DealNameDto deal;

  private String expectedExitQuarter;

  private Long id;

  private String name;

  private String potential;
}
