package com.africinvest.erp.service.impl.Financial;

import com.africinvest.erp.converters.mappers.FinancialMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.financial.Financial;
import com.africinvest.erp.domain.financial.FinancialInsurance;
import com.africinvest.erp.dto.financial.FinancialInsuranceDto;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.financial.FinancialBankingRepository;
import com.africinvest.erp.repository.financial.FinancialClassicRepository;
import com.africinvest.erp.repository.financial.FinancialInsuranceRepository;
import com.africinvest.erp.repository.financial.FinancialRepository;
import com.africinvest.erp.service.Financial.IFinancialInsuranceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FinancialInsuranceServiceImpl implements IFinancialInsuranceService {

  private final FinancialInsuranceRepository financialInsuranceRepo;

  private final FinancialBankingRepository financialBankingRepo;

  private final FinancialClassicRepository financialClassicRepo;

  private final FinancialRepository financialRepo;

  private final CompanyRepository companyRepo;

  private final FinancialMapper financialMapper;

  @Override
  public FinancialInsuranceDto getFinancialInsuranceById(Long id) {
    return financialMapper.financialInsuranceToFinancialInsuranceDto(
        financialInsuranceRepo.findById(id).orElse(null));
  }

  @Override
  @Transactional
  public FinancialInsuranceDto getComparatorFinancialInsurance(Long companyId, Integer year,
      String report) {
    Company company = companyRepo.findById(companyId).orElse(null);
    Financial iFinancial = new Financial();
    for (Financial financial : company.getFinancials()) {
      if (financial.getYear().equals(year) && financial.getFinancialType().getValue()
          .equalsIgnoreCase(report)) {
        iFinancial = financial;
      }
    }
    if (iFinancial.getId() != null) {
      return financialMapper.financialInsuranceToFinancialInsuranceDto(
          (FinancialInsurance) iFinancial);
    } else {
      return null;
    }
  }

}
