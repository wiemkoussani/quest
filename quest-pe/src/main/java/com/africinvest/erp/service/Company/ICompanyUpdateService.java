package com.africinvest.erp.service.Company;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.company.CompanyKeyDateDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import java.util.List;
import jakarta.transaction.Transactional;

public interface ICompanyUpdateService {

  @Transactional
  CompanyDetailsDto updateCompany(CompanyDetailsDto companyDetails) throws AfricinvestEntitySummaryNotFoundException;

  void saveParentGroupLinks(Company savedCompany);

  void updateCompanyLegalFiles(Company company, List<DocumentDto> legalFiles);

  void updateCompanySectorParticipation(Company company, List<GICSParticipationDto> sectorsParticipationDto);

  void updateCompanyCountriesParticipation(Company company, List<LocationParticipationDto> locationParticipationDtos);

  void updateCompanyTags(Company company, List<AfricinvestEntityDto> tagsDtos);

  void updateCompanyKeyDates(Company company, List<CompanyKeyDateDto> keyDatesDto);

  CompanyDetailsDto updateCompanyCurrency(Long companyId, CurrencyDto currency);
}
