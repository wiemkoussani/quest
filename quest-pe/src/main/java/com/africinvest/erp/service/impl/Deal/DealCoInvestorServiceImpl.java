package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.agentic.model.deal.CoInvestorModelDTO;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.dto.company.CoInvestorDto;
import com.africinvest.erp.exception.custom.CompanyNotFoundException;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.Deal.IDealCoInvestorService;
import com.africinvest.erp.service.coInvestor.ICoInvestorService;
import java.util.Set;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DealCoInvestorServiceImpl implements IDealCoInvestorService {

  private final ICoInvestorService coInvestorService;
  private final ICompanyService companyService;
  private final CompanyMapper companyMapper;


  @Override
  @Transactional
  public CoInvestorDto saveCoInvestorByDeal(Long entityId, CoInvestorDto coInvestor){
    return coInvestorService.saveCoInvestorByEntity(entityId, coInvestor, true);

  }

  @Override
  @Transactional
  public Set<CoInvestorDto> getCoInvestorsListByDeal(Long entityId, Integer revisionId){
    return coInvestorService.getCoInvestorsListByEntity(entityId, revisionId, true);
  }

  @Override
  @Transactional
  public Set<CoInvestorModelDTO> getCoInvestorsModelListByDeal(Long entityId, Integer revisionId) {
    Company company = companyService.findCompanyByEntityIdAndRevisionId(true, entityId, revisionId);
    if (company != null) {
      return companyMapper.coInvestorSetToCoInvestorModelDtoSet(company.getCoInvestors());
    } else {
      throw new CompanyNotFoundException("Company could not be null");
    }
  }

}
