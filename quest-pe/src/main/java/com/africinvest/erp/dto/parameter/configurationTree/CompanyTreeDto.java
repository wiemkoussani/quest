package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.CommitteeDecisionParameterDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.FinancialTypeDto;
import com.africinvest.erp.dto.parameter.MeetingCategoryDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import com.africinvest.erp.dto.receivable.ReceivableTypeParamDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
public class CompanyTreeDto {

  private ArrayList<SectorDto> sectors;

  private ArrayList<ParameterDto> alertType;

  private ArrayList<ParameterDto> businessModelType;

  private ArrayList<MeetingCategoryDto> meetingType;

  private ArrayList<ReceivableTypeParamDto> receivableType;

  private ArrayList<ReceivableTypeParamDto> payableType;

  private ArrayList<ParameterDto> statusReceivableValidation;

  private ArrayList<ParameterDto> statusReceivablePayment;

  private ArrayList<FinancialTypeDto> financialType;

  private ArrayList<ParameterDto> financialStatus;

  private ArrayList<ParameterDto> financialSector;

  private ArrayList<ParameterDto> companyLegalForm;

  private ArrayList<ParameterDto> exitType;

  private ArrayList<ParameterDto> shareholdingType;

  private ArrayList<ParameterDto> monitoringCategory;

  private ArrayList<CommitteeDecisionParameterDto> committeeDecision;

  private ArrayList<ParameterDto> mainReason;
  private ArrayList<ParameterDto> committeeStatus;

  private ArrayList<ParameterDto> dealCompanyType;


}
