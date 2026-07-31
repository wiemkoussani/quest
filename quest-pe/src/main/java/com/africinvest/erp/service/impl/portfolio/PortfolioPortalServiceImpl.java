package com.africinvest.erp.service.impl.portfolio;

import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.FinancialMapper;
import com.africinvest.erp.domain.commons.GICSParticipation;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.financial.FinancialAnalysis;
import com.africinvest.erp.dto.financial.FinancialPortalDto;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.service.portfolio.IPortfolioPortalService;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PortfolioPortalServiceImpl implements IPortfolioPortalService {

  final DealRepository dealRepository;

  private final SessionBean sessionBean;

  private final InvestorPortalSession investorSessionBean;

  private final IPortfolioService portfolioService;
  private final CompanyMapper companyMapper;

  private final FinancialMapper financialMapper;


  @Override
  @Transactional
  public FinancialPortalDto getFinancials(Long dealId) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    return financialMapper.dealToFinancialPortalDto(deal);
  }


  @Override
  @Transactional
  public List<CompanyNameDto> getFinancialComparatorCompanies(FinancialAnalysis financialAnalysis) {
    Long investorId = sessionBean.getUser().getInvestor().getId();
    return getPortalFinancialComparatorCompanies(financialAnalysis, investorId);
  }


  @Override
  @Transactional
  public List<CompanyNameDto> getPortalFinancialComparatorCompanies(
      FinancialAnalysis financialAnalysis) {
    Long investorId = investorSessionBean.getActiveInvestor().getId();
    return getPortalFinancialComparatorCompanies(financialAnalysis, investorId);
  }

  public List<CompanyNameDto> getPortalFinancialComparatorCompanies(FinancialAnalysis financialAnalysis, Long investorId) {
    List<Deal> deals = portfolioService.findAllPortfoliosByInvestor(investorId);
    List<CompanyNameDto> companiesDto = new ArrayList<>();
    List<Company> companies = new ArrayList<>();
    for (Deal deal : deals) {
      companies.add(deal.getCompany());
    }
    companies = filterCompaniesById(companies, financialAnalysis.getCompanies());
    companies = filterCompaniesByCountryIds(companies, financialAnalysis.getCountries());
    companies = filterCompaniesByFinancialESGSectorValue(companies, financialAnalysis.getFinancialSector());
    companies = filterCompaniesBySectorIds(companies, financialAnalysis.getSectors());
    companies = filterCompaniesByFundIds(companies, financialAnalysis.getFunds());
    for (Company company : companies) {
      CompanyNameDto companyDto;
      companyDto = companyMapper.companyToCompanyNameDto(company);
      companyDto.setSector(company.getFinancialESGSector().getValue());
      companiesDto.add(companyDto);
    }
    return companiesDto;
  }

  public List<Company> filterCompaniesByCountryIds(List<Company> companies, List<Long> countryIds) {
    if (!countryIds.isEmpty() && !companies.isEmpty()) {
      List<Company> filtredCompanies = new ArrayList<>();
      for (Long countryId : countryIds) {
        for (Company company : companies) {
          if (company.getFullAddress() != null
              && company.getFullAddress().getCountry() != null
              && company.getFullAddress().getCountry().getId().equals(countryId)) {
            filtredCompanies.add(company);
          }
        }
      }
      companies = filtredCompanies;
    }
    return companies;
  }


  public List<Company> filterCompaniesByFundIds(List<Company> companies, List<Long> fundIds) {
    if (!fundIds.isEmpty() && !companies.isEmpty()) {
      List<Company> filtredCompanies = new ArrayList<>();
      for (Long fundId : fundIds) {
        for (Company company : companies) {
          for (Deal deal : company.getDeals()) {
            if (deal.getFirstInvestment() != null) {
              if (deal.getFirstInvestment().getInvestmentEntity() != null) {
                if (deal.getFirstInvestment().getInvestmentEntity().getId().equals(fundId)) {
                  filtredCompanies.add(company);
                }
              }
            }
          }
        }
      }
      companies = filtredCompanies;
    }
    return companies;
  }

  public List<Company> filterCompaniesBySectorIds(List<Company> companies, List<Long> sectorIds) {
    if (!sectorIds.isEmpty() && !companies.isEmpty()) {
      List<Company> filtredCompanies = new ArrayList<>();
      for (Long sectorId : sectorIds) {
        for (Company company : companies) {
          for (GICSParticipation sector : company.getSectorsParticipation()) {
            if (sector.getSector().getId().equals(sectorId)) {
              filtredCompanies.add(company);
            }
          }
        }
      }
      companies = filtredCompanies;
    }
    return companies;
  }

  public List<Company> filterCompaniesByFinancialESGSectorValue(List<Company> companies, List<String> financialESGSectorValues) {
    if (!financialESGSectorValues.isEmpty() && !companies.isEmpty()) {
      List<Company> filtredCompanies = new ArrayList<>();
      for (String sector : financialESGSectorValues) {
        for (Company company : companies) {
          if (company.getFinancialESGSector().getValue().equalsIgnoreCase(sector)) {
            filtredCompanies.add(company);
          }
        }
      }
      companies = filtredCompanies;
    }
    return companies;
  }

  public List<Company> filterCompaniesById(List<Company> companies, List<Long> companyIds) {
    if (!companyIds.isEmpty() && !companies.isEmpty()) {
      List<Company> filtredCompanies = new ArrayList<>();
      for (Long companyId : companyIds) {
        for (Company company : companies) {
          if (company.getId().equals(companyId)) {
            filtredCompanies.add(company);
          }
        }
      }
      companies = filtredCompanies;
    }
    return companies;
  }

}
