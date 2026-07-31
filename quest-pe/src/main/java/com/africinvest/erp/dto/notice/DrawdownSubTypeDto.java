package com.africinvest.erp.dto.notice;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.enumerations.AllocationTypeEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DrawdownSubTypeDto {

  private Long id;

  private String label;

  private Double amount;

  private Date date;

  private int order;

  private DrawdownDto drawdown;

  private CompanyNameDto company;

  private InvestorCashflowTypeDto investorCashflowType;

  private List<DrawdownSubTypeRecordDto> records = new ArrayList<DrawdownSubTypeRecordDto>();

  private Map<String, DrawdownSubTypeRecordDto> recordByInvestor = new HashMap<String, DrawdownSubTypeRecordDto>();

  private AllocationTypeEnum allocationType;
}
