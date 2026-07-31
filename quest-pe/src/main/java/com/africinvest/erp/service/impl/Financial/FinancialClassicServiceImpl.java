package com.africinvest.erp.service.impl.Financial;

import com.africinvest.erp.converters.mappers.FinancialMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.financial.Financial;
import com.africinvest.erp.domain.financial.FinancialClassic;
import com.africinvest.erp.dto.financial.FinancialClassicDto;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.financial.FinancialBankingRepository;
import com.africinvest.erp.repository.financial.FinancialClassicRepository;
import com.africinvest.erp.repository.financial.FinancialInsuranceRepository;
import com.africinvest.erp.repository.financial.FinancialRepository;
import com.africinvest.erp.service.Financial.IFinancialClassicService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FinancialClassicServiceImpl implements IFinancialClassicService {


  private final FinancialClassicRepository financialClassicRepo;

  private final FinancialBankingRepository financialBankingRepo;

  private final FinancialInsuranceRepository financialInsuranceRepo;

  private final FinancialRepository financialRepo;

  private final CompanyRepository companyRepo;

  private final FinancialMapper financialMapper;

  @Override
  public FinancialClassicDto getFinancialClassicById(Long id) {
    return financialMapper.financialClassicToFinancialClassicDto(
        financialClassicRepo.findById(id).orElse(null));
  }

  @Override
  @Transactional
  public FinancialClassicDto getComparatorFinancialClassic(Long companyId, Integer year,
      String report) {
    Company company = companyRepo.findById(companyId).orElse(null);
    Financial cFinancial = new Financial();
    for (Financial financial : company.getFinancials()) {
      if (financial.getYear().equals(year) && financial.getFinancialType().getValue()
          .equalsIgnoreCase(report)) {
        cFinancial = financial;
      }
    }
    if (cFinancial.getId() != null) {
      return financialMapper.financialClassicToFinancialClassicDto(((FinancialClassic) cFinancial));
    } else {
      return null;
    }

  }

}
