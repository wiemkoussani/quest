package com.africinvest.erp.service.impl.dealAndCompanyOpportunity;

import com.africinvest.erp.beans.CompanyPortalSession;
import com.africinvest.erp.converters.mappers.CompanyOpportunityMapper;
import com.africinvest.erp.converters.mappers.StatusHistoryMapper;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.CompanyOpportunity;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.task.StatusHistoryDto;
import com.africinvest.erp.repository.dealAndCompanyOpportunity.CompanyOpportunityRepository;
import com.africinvest.erp.repository.task.CompanyOpportunityStatusHistoryRepository;
import com.africinvest.erp.service.dealAndCompanyOpportunity.ICompanyOpportunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CompanyOpportunityServiceImpl implements ICompanyOpportunityService {

  private final CompanyOpportunityRepository companyOpportunityRepository;

  private final CompanyPortalSession companyPortalSession;

  private final CompanyOpportunityMapper companyOpportunityMapper;

  private final CompanyOpportunityStatusHistoryRepository companyOpportunityStatusHistoryRepository;


  private final StatusHistoryMapper statusHistoryMapper;

  @Override
  public ResultListWrapper<CompanyDetailsDto> getCompanyOpportunityBySicarCompany(int page, int itemPerPage) {
    CompanyPortalUser userSession = companyPortalSession.getUser();
    Long companyId = userSession.getCompany().getId();
    List<CompanyOpportunity> companyOpportunityList = companyOpportunityRepository
        .findBySicarCompanyIdOrderByIdDesc(companyId, PageRequest.of(page - 1, itemPerPage))
        .getContent();

    List<CompanyDetailsDto> companyDetailsDtoList = companyOpportunityList
        .stream()
        .map(companyOpportunityMapper::companyOpportunityToCompanyDetailsDto)
        .toList();
    return new ResultListWrapper<>(companyOpportunityRepository.countBySicarCompanyId(companyId), companyDetailsDtoList);
  }

  @Override
  public List<StatusHistoryDto> getCompanyOpportunityStatusHistory(Long companyId) {
    return companyOpportunityStatusHistoryRepository.findByCompanyOpportunityId(companyId).stream().map(statusHistoryMapper::companyOpportunityStatusHistoryToStatusHistoryDto).toList();
  }

  @Override
  public Boolean checkNameExistence(String companyName) {
    return companyOpportunityRepository.countByNameAndSicarCompanyAndStatusNotRejected(companyName, companyPortalSession.getUser().getCompany()) > 0;
  }

  @Override
  public Boolean checkShortNameExistence(String companyName) {
    return companyOpportunityRepository.countByShortNameAndSicarCompanyAndStatusNotRejected(companyName, companyPortalSession.getUser().getCompany()) > 0;

  }

  @Override
  public Boolean checkCompanyOpportunityIdExistence(String companyId) {
    return companyOpportunityRepository.countByUniqueIdentifierAndSicarCompanyAndStatusNotRejected(companyId, companyPortalSession.getUser().getCompany()) > 0;

  }

  @Override
  public Map<String, Boolean> checkNameOrShortNameExistence(Object companyNameShortName) {
    LinkedHashMap details = (LinkedHashMap) companyNameShortName;
    Map<String, Boolean> result = new HashMap<>();
    result.put("isDuplicatedName", companyOpportunityRepository.countByNameAndSicarCompanyAndStatusNotRejected((String) details.get("name"), companyPortalSession.getUser().getCompany()) > 0);
    result.put("isDuplicatedShortName",
        companyOpportunityRepository.countByShortNameAndSicarCompanyAndStatusNotRejected((String) details.get("shortName"), companyPortalSession.getUser().getCompany()) > 0);
    return result;
  }

  @Override
  public List<CompanyDetailsDto> getCompaniesOpportunityByWord(String word) {
    List<CompanyDetailsDto> result;

    List<CompanyOpportunity> companyOpportunities = companyOpportunityRepository
        .searchByNameAndSicarCompanyAndStatusValidated(word, companyPortalSession.getUser().getCompany());

    result = companyOpportunities.stream().map(companyOpportunityMapper::companyOpportunityToCompanyDetailsDto)
        .toList();
    return result;
  }
}
