package com.africinvest.erp.dto.importExcel.company;

import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealDto;
import com.africinvest.erp.dto.workflow.CustomWorkflowDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompanyAndDealDto {

  CompanyDetailsDto company;
  DealDto deal;
  CustomWorkflowDto workflow;
}
