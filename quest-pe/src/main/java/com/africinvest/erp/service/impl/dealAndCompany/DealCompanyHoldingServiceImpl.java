package com.africinvest.erp.service.impl.dealAndCompany;

import com.africinvest.erp.converters.mappers.DealMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.HeldHistory;
import com.africinvest.erp.dto.CompanyHoldingDetailsDto;
import com.africinvest.erp.dto.deal.HeldHistoryDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.HeldHistoryRepository;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.dealAndCompany.IDealCompanyHoldingService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DealCompanyHoldingServiceImpl implements IDealCompanyHoldingService {

  private final CompanyRepository companyRepository;

  private final DealRepository dealRepository;

  private final HeldHistoryRepository heldHistoryRepository;

  private final AuditUtils auditUtils;

  private final ICompanyService companyService;

  private final DealMapper dealMapper;


  @Override
  @Transactional
  public HeldHistoryDto saveHeldHistory(Long dealId, HeldHistoryDto dto)
      throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException();
    } else {
      HeldHistory heldHistory = dealMapper.heldHistoryDtoToHeldHistory(dto);
      heldHistory.setDeal(deal);
      return dealMapper.heldHistoryToHeldHistoryDto(heldHistoryRepository.save(heldHistory));
    }
  }

  @Override
  public List<HeldHistoryDto> getHeldHistoriesByDeal(Long dealId) {
    return heldHistoryRepository.findByDealId(dealId).stream()
        .map(dealMapper::heldHistoryToHeldHistoryDto).collect(Collectors.toList());
  }

  @Override
  public CompanyHoldingDetailsDto getHoldingDetails(Long companyId, Integer revisionId)
      throws DealNotFoundException {
    Company originalCompany = companyService.findCompanyByEntityIdAndRevisionId(false, companyId,
        revisionId);
    CompanyHoldingDetailsDto dto = new CompanyHoldingDetailsDto();
    dto.setHoldingCompany(originalCompany.getHoldingCompany());
    dto.setSubsidiaryOfHoldingCompany(originalCompany.getSubsidiaryOfHoldingCompany());
    dto.setHoldingCompanyLicenceType(originalCompany.getHoldingCompanyLicenceType());
    return dto;
  }


  @Override
  @Transactional
  public void saveHoldingDetails(Long companyId,
      CompanyHoldingDetailsDto companyHoldingDetailsDto) {
    Company originalCompany = companyRepository.findById(companyId).orElse(null);
    if (originalCompany != null) {
      auditUtils.activateDealAudit(originalCompany);
    }
    originalCompany.setHoldingCompany(companyHoldingDetailsDto.getHoldingCompany());
    originalCompany.setSubsidiaryOfHoldingCompany(
        companyHoldingDetailsDto.getSubsidiaryOfHoldingCompany());
    originalCompany.setHoldingCompanyLicenceType(
        companyHoldingDetailsDto.getHoldingCompanyLicenceType());
  }
}
