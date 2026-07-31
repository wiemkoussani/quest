package com.africinvest.erp.dto.dashboard;

import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardPtfCompaniesDataDto {

  private Long id;

  private Date creationDate;

  private int watchNumber;

  private int ptfNumber;
}
