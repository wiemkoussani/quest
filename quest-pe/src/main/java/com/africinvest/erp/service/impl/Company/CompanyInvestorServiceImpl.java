package com.africinvest.erp.service.impl.Company;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.service.Company.ICompanyInvestorService;
import com.africinvest.erp.service.Company.ICompanyService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyInvestorServiceImpl implements ICompanyInvestorService {

  private final InvestorRepository investorRepository;
  private final ICompanyService companyService;

  @Override
  @Transactional
  public void removeCompanyInvestor(Long investorId) {
    Investor investor = investorRepository.findById(investorId).orElse(null);
    companyService.remove(investor.getInvestorEntity().getId());
  }
}
