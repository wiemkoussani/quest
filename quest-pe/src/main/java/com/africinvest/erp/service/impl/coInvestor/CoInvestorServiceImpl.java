package com.africinvest.erp.service.impl.coInvestor;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.company.CoInvestor;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.dto.company.CoInvestorDto;
import com.africinvest.erp.exception.custom.CompanyNotFoundException;
import com.africinvest.erp.repository.company.CoInvestorRepository;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.coInvestor.ICoInvestorService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.Set;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CoInvestorServiceImpl implements ICoInvestorService {

  private final CoInvestorRepository coInvestorRepository;
  private final AuditUtils auditUtils;
  private final ICompanyService companyService;
  private final CompanyMapper companyMapper;

  @Override
  public void deleteCoInvestor(Long id) {
    CoInvestor coInvestor = coInvestorRepository.findById(id).orElse(null);
    if (coInvestor != null) {
      auditUtils.activateDealAudit(coInvestor.getCompany());
    }
    coInvestorRepository.deleteById(id);
  }

  @Override
  @Transactional
  public CoInvestorDto saveCoInvestorByEntity(Long entityId, CoInvestorDto coInvestor,
      boolean... throughDeal){

    Company company = companyService.extractCompany((throughDeal.length > 0), entityId);
    if (company != null) {
      auditUtils.activateDealAudit(company);
      CoInvestor coInvestorToSave = companyMapper.coInvestorDtoToCoInvestor(coInvestor);
      coInvestorToSave.setCompany(company);
      CoInvestor savedCoInvestor = coInvestorRepository.save(coInvestorToSave);
      coInvestor.setId(savedCoInvestor.getId());
      return coInvestor;
    } else {
      throw new CompanyNotFoundException("Company could not be null");
    }
  }

  @Override
  @Transactional
  public Set<CoInvestorDto> getCoInvestorsListByEntity(Long entityId, Integer revisionId,
      boolean... throughDeal){
    Company company = companyService.findCompanyByEntityIdAndRevisionId((throughDeal.length > 0), entityId,
        revisionId);
    if (company != null) {
      return company.getCoInvestors().stream()
          .map(companyMapper::coInvestorToCoInvestorDto).collect(Collectors.toSet());
    } else {
      throw new CompanyNotFoundException("Company could not be null") ;
    }
  }
}
