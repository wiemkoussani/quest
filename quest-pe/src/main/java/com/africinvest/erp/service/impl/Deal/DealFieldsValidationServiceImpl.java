package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.DealMapper;
import com.africinvest.erp.converters.mappers.DealOverviewMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.dto.commons.ChangingStatusFieldsDto;
import com.africinvest.erp.dto.company.CompanyFieldsValidationDto;
import com.africinvest.erp.dto.deal.DealFieldsValidationDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.InvestmentEntityRepository;
import com.africinvest.erp.service.Deal.IDealFieldsValidationService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealFieldsValidationServiceImpl implements IDealFieldsValidationService {

  private final CompanyRepository companyRepository;
  private final DealRepository dealRepository;
  private final InvestmentEntityRepository investmentEntityRepository;
  private final ICompanyDealService companyDealService;
  private final CompanyMapper companyMapper;
  private final DealMapper dealMapper;
  private final DealOverviewMapper dealOverviewMapper;

  @Override
  @Transactional
  public void saveFieldToChangeDealStatus(ChangingStatusFieldsDto dto)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(dto.getDeal().getId()).orElse(null);
    Company company = companyRepository.findById(dto.getCompany().getId()).orElse(null);
    deal = dealMapper.dealFieldsValidationDtoToDeal(dto.getDeal(), deal);
    company = companyMapper.companyFieldsValidationDtoToCompany(dto.getCompany(), company);
    if (deal != null) {
      if (deal.getFirstInvestment() != null) {
        InvestmentEntity firstInvestment = deal.getFirstInvestment();
        firstInvestment = investmentEntityRepository.save(firstInvestment);
        deal.setFirstInvestment(firstInvestment);
      }
      dealRepository.save(deal);
    } else {
      throw new DealNotFoundException();
    }
    if (company != null) {
      companyDealService.save(company);
    } else {
      throw new CompanyNotFoundException();
    }

  }

  @Override
  @Transactional
  public ChangingStatusFieldsDto getFieldValidationToChangeDealStatus(Long dealId)
      throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    ChangingStatusFieldsDto dto = new ChangingStatusFieldsDto();
    if (deal != null) {
      Company company = companyRepository.findById(deal.getCompany().getId()).orElse(null);
      CompanyFieldsValidationDto companyDto =
          companyMapper.companyToCompanyFieldsValidation(company);
      DealFieldsValidationDto dealDto = dealOverviewMapper.dealToDealFieldsValidationDto(deal);
      dto.setCompany(companyDto);
      dto.setDeal(dealDto);
    } else {
      throw new DealNotFoundException();
    }
    return dto;
  }

}
