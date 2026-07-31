package com.africinvest.erp.service.impl.Company;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.company.CoInvestor;
import com.africinvest.erp.dto.company.CoInvestorDto;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.service.Company.ICompanyCoInvestorService;
import com.africinvest.erp.service.coInvestor.ICoInvestorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CompanyCoInvestorServiceImpl implements ICompanyCoInvestorService {

  private final CompanyRepository companyRepository;
  private final CompanyMapper companyMapper;
  private final ICoInvestorService coInvestorService;


  @Override
  @Transactional
  public CoInvestorDto saveCoInvestorByCompany(Long entityId, CoInvestorDto coInvestor) {
    return coInvestorService.saveCoInvestorByEntity(entityId, coInvestor, false);

  }

  @Override
  @Transactional
  public Set<CoInvestorDto> getCoInvestorsListByCompany(Long entityId, Integer revisionId) {
    return coInvestorService.getCoInvestorsListByEntity(entityId, revisionId, false);
  }


  @Override
  public List<CoInvestorDto> getDeletedCompanyCoInvestors(Long companyId, Integer revisionNumber) {
    List<CoInvestorDto> coInvestorDtos = new ArrayList<>();
    List<CoInvestor> coInvestors = companyRepository.getRemovedCoInvestors(companyId,
        revisionNumber);
    for (CoInvestor coInvestor : coInvestors) {
      coInvestorDtos.add(companyMapper.coInvestorToCoInvestorDto(coInvestor));
    }
    return coInvestorDtos;
  }

}
