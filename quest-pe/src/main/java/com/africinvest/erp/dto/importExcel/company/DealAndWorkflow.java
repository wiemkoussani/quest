package com.africinvest.erp.dto.importExcel.company;

import com.africinvest.erp.domain.workflow.CustomWorkflow;
import com.africinvest.erp.dto.deal.DealDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DealAndWorkflow {

  DealDto deal;
  CustomWorkflow workflow;
}
