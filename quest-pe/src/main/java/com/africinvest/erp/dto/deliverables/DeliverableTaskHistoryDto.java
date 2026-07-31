package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.company.CompanyNameDto;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;


@Getter
@Setter
public class DeliverableTaskHistoryDto {
  private Long id;

  private String name;

  private String status;

  private CompanyNameDto companyValidator;

  private Date creationDate;
}
