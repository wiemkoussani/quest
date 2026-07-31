package com.africinvest.erp.service.Company;

import com.africinvest.erp.dto.company.CompanyKeyDateParameterDto;
import com.africinvest.erp.dto.company.CompanyParameters;
import com.africinvest.erp.dto.company.CompanySummaryParametersDto;
import com.africinvest.erp.dto.company.MeetingParametersDto;
import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;
import com.africinvest.erp.dto.fund.ActionParametersDto;
import com.africinvest.erp.dto.parameter.OtherParameterDto;
import com.africinvest.erp.enumerations.ParameterSectionEnum;
import java.util.List;
import java.util.Map;

public interface ICompanyParameterService {

  CompanyParameters getCompanyParameters();

  MeetingParametersDto getMeetingParameters();

  ActionParametersDto getActionParameters();


  Map<String, List<FieldConfigurationShortcutDto>> getOverviewFields();

  Map<String, List<FieldConfigurationShortcutDto>> getAboutCompanyFields();


  List<FieldConfigurationShortcutDto> getAboutDealCompanyFields(Long companyId);

  List<FieldConfigurationShortcutDto> getOverviewFieldsByDealCurrentStatus(Long dealStatusId);

  CompanySummaryParametersDto getCompanySummaryParameters();

  List<CompanyKeyDateParameterDto> getCompanyKeyDate();


  List<OtherParameterDto> getOtherParamBySection(ParameterSectionEnum section);
}
