package com.africinvest.erp.service.impl.Financial;

import com.africinvest.erp.converters.mappers.FinancialMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.financial.Financial;
import com.africinvest.erp.domain.financial.FinancialBanking;
import com.africinvest.erp.dto.financial.FinancialBankingDto;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.financial.FinancialBankingRepository;
import com.africinvest.erp.repository.financial.FinancialClassicRepository;
import com.africinvest.erp.repository.financial.FinancialInsuranceRepository;
import com.africinvest.erp.repository.financial.FinancialRepository;
import com.africinvest.erp.service.Financial.IFinancialBankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FinancialBankingServiceImpl implements IFinancialBankingService {


  private final FinancialBankingRepository financialBankingRepo;

  private final FinancialClassicRepository financialClassicRepo;

  private final FinancialInsuranceRepository financialInsuranceRepo;

  private final FinancialRepository financialRepo;

  private final CompanyRepository companyRepo;

  private final FinancialMapper financialMapper;

  @Override
  public FinancialBankingDto getFinancialBankingById(Long id) {
    return financialMapper.financialBankingToFinancialBankingDto(
        financialBankingRepo.findById(id).orElse(null));
  }

  @Override
  @Transactional
  public FinancialBankingDto getComparatorFinancialBanking(Long companyId, Integer year,
      String report) {
    Company company = companyRepo.findById(companyId).orElse(null);
    Financial bFinancial = new Financial();
    for (Financial financial : company.getFinancials()) {
      if (financial.getYear().equals(year) && financial.getFinancialType().getValue()
          .equalsIgnoreCase(report)) {
        bFinancial = financial;
      }
    }
    if (bFinancial.getId() != null) {
      return financialMapper.financialBankingToFinancialBankingDto((FinancialBanking) bFinancial);
    } else {
      return null;
    }
  }

}
