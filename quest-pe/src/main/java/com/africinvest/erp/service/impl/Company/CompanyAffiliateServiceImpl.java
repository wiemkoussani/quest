package com.africinvest.erp.service.impl.Company;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Affiliate;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.company.AffiliateDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.exception.custom.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.AffiliateRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.service.Company.ICompanyAffiliateService;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.DynamicLink.ICompanyDynamicLinkService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import com.africinvest.erp.service.DynamicLink.IInvestorDynamicLinkService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyAffiliateServiceImpl implements ICompanyAffiliateService {

  private final CompanyRepository companyRepository;
  private final DealRepository dealRepository;
  private final AfricinvestEntityRepository africinvestEntityRepository;
  private final AffiliateRepository affiliateRepository;
  private final AuditUtils auditUtils;
  private final ICompanyService companyService;
  private final CompanyMapper companyMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final DynamicLinkRepository dynamicLinkRepo;
  private final FundRepository fundRepository;
  private final ICompanyDynamicLinkService iCompanyDynamicLinkService;
  private final IContactDynamicLinkService iContactDynamicLinkService;
  private final IInvestorDynamicLinkService iInvestorDynamicLinkService;

  @Override
  @Transactional
  public AffiliateDto saveAffiliateByEntity(Long entityId, AffiliateDto affiliateDto,
      boolean... throughDeal){
    Company company = extractCompany((throughDeal.length > 0), entityId);
    if (company != null) {
      auditUtils.activateDealAudit(company);
      Affiliate affiliateDom = companyMapper.affiliateDtoToAffiliate(affiliateDto);
      affiliateDom.setCompany(company);
      AfricinvestEntity affiliateName = africinvestEntityRepository.findById(
          affiliateDto.getName().getId()).orElse(null);
      affiliateDom.setName(affiliateName);
      // save boardRepresentatives
      List<AfricinvestEntity> boardRepresentatives = new ArrayList<>();
      for (AfricinvestEntityDto representativeDto : affiliateDto.getBoardRepresentatives()) {
        boardRepresentatives.add(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(representativeDto));
      }
      if (affiliateDto.getId() != null) {
        Affiliate oldAffiliate = affiliateRepository.findById(affiliateDto.getId())
            .orElse(null);

//        deleteAffiliateDynamicLink(oldAffiliate);
      }
      affiliateDom.setBoardRepresentatives(boardRepresentatives);
      Affiliate savedAffiliate = affiliateRepository.save(affiliateDom);
      company.getAffiliates().add(savedAffiliate);
      AffiliateDto affiliateToBeReturned = companyMapper.affiliateToAffiliateDto(savedAffiliate);
      affiliateToBeReturned.setBoardRepresentatives(affiliateDto.getBoardRepresentatives());
//      saveDealAffiliatesDynamicLinks(company,affiliateDto);
      return affiliateToBeReturned;
    } else {
      throw new CompanyNotFoundException("Company could not be null");
    }
  }

  @Override
  public void saveDealAffiliatesInvestorDynamicLinks(AfricinvestEntitySummary summary, AfricinvestEntitySummary companyEntity,
      Company company) {
    iInvestorDynamicLinkService.saveDealInvestorDynamicLinks(summary, company, companyEntity,
        LinkTypeEnum.AFFILIATE.getLabelKey(), null, DynamicLinkTypeIdentifierEnum.AFFILIATE.getLabelKey());
  }

  @Override
  public void saveDealAffiliatesFundDynamicLinks(AfricinvestEntitySummary summary, AfricinvestEntitySummary companyEntity,
      Company company) {
    Fund relatedFund = fundRepository.findById(summary.getId()).get();
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndFund_IdAndLinkTypeAndTypeIdentifier(
            summary.getId(),
            relatedFund.getId(),
            LinkTypeEnum.AFFILIATE.getLabelKey(),
            DynamicLinkTypeIdentifierEnum.AFFILIATE.getLabelKey());

    DynamicLink savedFundDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndFund_IdAndLinkTypeAndTypeIdentifier(
            relatedFund.getId(),
            summary.getId(),
            LinkTypeEnum.AFFILIATE.getLabelKey(),
            DynamicLinkTypeIdentifierEnum.AFFILIATE.getLabelKey());

    if (savedFundDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              relatedFund,
              companyEntity,
              LinkTypeEnum.AFFILIATE.getLabelKey(),
              null,
              relatedFund.getName(),
              AfricinvestEntityEnumType.FUND,
              DynamicLinkTypeIdentifierEnum.AFFILIATE.getLabelKey());

      dynamicLinkRepo.save(dynamicLink);
    }

    if (savedDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              company,
              summary,
              LinkTypeEnum.AFFILIATE.getLabelKey(),
              null,
              company.getName(),
              AfricinvestEntityEnumType.COMPANY,
              DynamicLinkTypeIdentifierEnum.AFFILIATE.getLabelKey());
      dynamicLinkRepo.save(dynamicLink);
    }
  }

  @Override
  public void saveDealAffiliatesCompanyDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity) {
    iCompanyDynamicLinkService.saveDealCompanyDynamicLinks(summary, company, companyEntity,
        LinkTypeEnum.AFFILIATE.getLabelKey(), null, DynamicLinkTypeIdentifierEnum.AFFILIATE.getLabelKey());
  }

  @Override
  public void saveDealAffiliatesContactDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity) {
    iContactDynamicLinkService.saveCompanyContactDynamicLinks(summary, company, companyEntity,
        LinkTypeEnum.AFFILIATE.getLabelKey(), null, DynamicLinkTypeIdentifierEnum.AFFILIATE.getLabelKey());
  }

  @Override
  @Transactional
  public List<AffiliateDto> getAffiliatesByEntity(Long entityId, Integer revisionId,
      boolean... throughDeal){
    Company company = companyService.findCompanyByEntityIdAndRevisionId((throughDeal.length > 0), entityId,
        revisionId);
    if (company != null) {
      return company.getAffiliates().stream()
          .map(affiliate -> companyMapper.affiliateToAffiliateDto(affiliate))
          .collect(Collectors.toList());
    } else {
      throw new CompanyNotFoundException("Company could not be null");
    }
  }

  @Override
  public void deleteAffiliate(Long id) {
    Affiliate affiliate = affiliateRepository.findById(id).orElse(null);
    auditUtils.activateDealAudit(affiliate.getCompany());
    affiliateRepository.deleteById(id);
    deleteAffiliateDynamicLink(affiliate);
  }

  public void deleteAffiliateDynamicLink(Affiliate affiliate) {
    Company company = affiliate.getCompany();
    AfricinvestEntitySummary summary = affiliate.getName().getSummary();
    deleteDynamicLinks(company, summary);
  }

  private void deleteDynamicLinks(Company company, AfricinvestEntitySummary summary) {
    if (company != null && summary != null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        iContactDynamicLinkService.deleteDealContactDynamicLinksWithLinkType(company, summary, LinkTypeEnum.AFFILIATE.getLabelKey());
      } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
        iCompanyDynamicLinkService.deleteCompanyDynamicLinksWithLinkType(company, summary, LinkTypeEnum.AFFILIATE.getLabelKey());
      } else if (summary.getType().equals(AfricinvestEntityEnumType.FUND)) {
        dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkType(company.getId(), summary.getId(),
            LinkTypeEnum.AFFILIATE.getLabelKey());
        dynamicLinkRepo.deleteByFund_IdAndEntitySummary_IdAndLinkType(summary.getId(), company.getId(),
            LinkTypeEnum.AFFILIATE.getLabelKey());
      } else if (summary.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
        iInvestorDynamicLinkService.deleteDealInvestorDynamicLinksWithLinkType(company, summary, LinkTypeEnum.AFFILIATE.getLabelKey());
      }
    }
  }

  private Company extractCompany(boolean fromDeal, Long entityId){
    if (fromDeal) {
      Deal deal = dealRepository.findById(entityId).orElse(null);
      if (deal != null) {
        return deal.getCompany();
      } else {
        throw new DealNotFoundException("Deal could not be null");
      }
    } else {
      return companyRepository.findById(entityId).orElse(null);
    }
  }
}
