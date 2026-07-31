package com.africinvest.erp.service.impl.Company;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.SPVMapper;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.domain.shareholding.Shareholding;
import com.africinvest.erp.domain.shareholding.ShareholdingSPV;
import com.africinvest.erp.domain.shareholding.ShareholdingStats;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.dto.shareholding.ShareholderDto;
import com.africinvest.erp.dto.shareholding.ShareholderParametersDto;
import com.africinvest.erp.dto.shareholding.ShareholdingDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStatsDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.RelationRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingStatsRepository;
import com.africinvest.erp.service.Company.ICompanyShareholdingService;
import com.africinvest.erp.service.DynamicLink.ICompanyDynamicLinkService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import com.africinvest.erp.service.DynamicLink.IInvestorDynamicLinkService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.Reporting.ReportingMapInitService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.impl.Deal.DealServiceImpl;
import com.africinvest.utils.CollectionUtils;
import com.africinvest.utils.audit.AuditUtils;
import java.util.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyShareholdingServiceImpl implements ICompanyShareholdingService {

  private final DocumentRepository documentRepository;
  private final IParameterTypesService parameterTypesService;
  private final DealRepository dealRepository;
  private final CompanyRepository companyRepository;
  private final SPVMapper spvMapper;
  private final ShareholdingRepository shareholdingRepository;
  private final ShareholdingStatsRepository shareholdingStatsRepository;
  private final RelationRepository relationRepository;
  private final SPVRepository spvRepository;
  private final ReportingMapInitService reportingMapInitService;
  private final DealServiceImpl dealService;
  private final AuditUtils auditUtils;
  private final CompanyMapper companyMapper;
  private final DocumentMapper documentMapper;
  private final IDocumentService documentService;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final SubmittedFormMapper submittedFormMapper;
  private final ISubmittedFormService submittedFormService;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final DynamicLinkRepository dynamicLinkRepo;
  private final FundRepository fundRepository;
  private final InvestorRepository investorRepository;
  private final ICompanyDynamicLinkService iCompanyDynamicLinkService;
  private final IContactDynamicLinkService iContactDynamicLinkService;
  private final IInvestorDynamicLinkService iInvestorDynamicLinkService;

  @Override
  public ShareholdingStatsDto saveCompanyShareholdingStats(Long dealId,
      ShareholdingStatsDto shareholdingStatsDto)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    ShareholdingStatsDto dto = new ShareholdingStatsDto();
    Company company = deal.getCompany();
    if (deal != null) {
      auditUtils.activateDealAudit(deal);
      if (company != null) {
        ShareholdingStats savedshareholdingStats = new ShareholdingStats();
        ShareholdingStats shareholdingStatsDom =
            companyMapper.shareholdingStatsDtoToShareholdingStats(shareholdingStatsDto);
        savedshareholdingStats.setCompany(company);
        savedshareholdingStats = shareholdingStatsRepository.save(shareholdingStatsDom);
        company.setShareholdingStats(savedshareholdingStats);
        companyRepository.save(company);
        dto = companyMapper.shareholdingStatsToShareholdingStatsDto(savedshareholdingStats);
      }
    }
    return dto;
  }

  @Override
  public ShareholdingStatsDto saveShareholdingStats(Long companyId,
      ShareholdingStatsDto shareholdingStatsDto)
      throws CompanyNotFoundException {
    Company company = companyRepository.findById(companyId).orElse(null);
    ShareholdingStatsDto dto = new ShareholdingStatsDto();
    if (company != null) {
      ShareholdingStats savedshareholdingStats = new ShareholdingStats();
      updateRemainingShareCount(company, shareholdingStatsDto);
      ShareholdingStats shareholdingStatsDom =
          companyMapper.shareholdingStatsDtoToShareholdingStats(shareholdingStatsDto);
      savedshareholdingStats.setCompany(company);
      savedshareholdingStats = shareholdingStatsRepository.save(shareholdingStatsDom);
      company.setShareholdingStats(savedshareholdingStats);
      companyRepository.save(company);
      dto = companyMapper.shareholdingStatsToShareholdingStatsDto(savedshareholdingStats);
    }
    return dto;
  }

  @Transactional
  public ShareholderDto saveCompanyShareholder(Long dealId, ShareholderDto shareholderDto,
      List<Long> ids)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      auditUtils.activateDealAudit(deal);
      if (deal.getCompany() != null) {
        Shareholding savedshareholding = null;
        Shareholding shareholdingDom = companyMapper.shareholderDtoToShareholder(shareholderDto);
        if (shareholderDto.getSubmittedForm() != null) {
          SubmittedFormDto submittedFormDto = submittedFormService.saveSubmittedForm(
              shareholderDto.getSubmittedForm());
          SubmittedForm submittedForm = submittedFormMapper.submittedFormDtoToSubmittedForm(
              submittedFormDto);
          shareholdingDom.setSubmittedForm(submittedForm);
        }

        if (shareholderDto.getId() != null) {
          Shareholding shareholding = shareholdingRepository.findById(shareholderDto.getId())
              .orElse(null);
          if (!shareholderDto.getDate().equals(shareholding.getDate().getTime())) {
            shareholdingDom.setId(null);
          }
          deleteShareholdingDynamicLink(shareholding);
        }
        shareholdingDom.setCompany(deal.getCompany());
        savedshareholding = shareholdingRepository.save(shareholdingDom);

        savedshareholding.getDocuments().clear();
        if (shareholderDto.getDocuments() != null) {
          List<Document> documents = new ArrayList<>();
          Document document;
          for (DocumentDto documentDto : shareholderDto.getDocuments()) {
            document = documentService.removeStagingTagFromDocument(documentDto);
            documents.add(document);
          }
          savedshareholding.getDocuments().addAll(documents);
          savedshareholding = shareholdingRepository.save(savedshareholding);
        }
        List<Shareholding> shareholders = CollectionUtils.toList(
            shareholdingRepository.findAllById(ids));
        shareholdingRepository.deleteAll(shareholders);
        ShareholderDto shareholderToReturn = companyMapper.shareholdingToShareHolderDto(
            savedshareholding);
        shareholderToReturn.setShareholder(shareholderDto.getShareholder());
        updateTotalNumberOfShares(deal.getCompany().getId());
        saveDealShareholderDynamicLinks(deal, shareholderDto);
        return shareholderToReturn;

      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }
  }

  private void saveDealShareholderDynamicLinks(Deal deal, ShareholderDto shareholderDto) {
    if (deal.getCompany() != null && shareholderDto.getShareholder() != null) {
      AfricinvestEntitySummary summary = africinvestEntitySummaryRepository.findById(shareholderDto.getShareholder().getId()).get();
      AfricinvestEntitySummary companyEntity = africinvestEntitySummaryRepository.findById(deal.getCompany().getId()).get();
      Company company = deal.getCompany();
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        saveDealShareholdersContactDynamicLinks(summary, company, companyEntity);
      } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
        saveDealShareholdersCompanyDynamicLinks(summary, company, companyEntity);
      } else if (summary.getType().equals(AfricinvestEntityEnumType.FUND)) {
        saveDealShareholdersFundDynamicLinks(summary, companyEntity, company);
      } else if (summary.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
        saveDealShareholdersInvestorDynamicLinks(summary, companyEntity, company);
      }
    }
  }

  @Override
  public void saveDealShareholdersInvestorDynamicLinks(AfricinvestEntitySummary summary, AfricinvestEntitySummary companyEntity,
      Company company) {
    iInvestorDynamicLinkService.saveDealInvestorDynamicLinks(summary, company, companyEntity,
        LinkTypeScopeEnum.SHAREHOLDER.getLabelKey(), null, DynamicLinkTypeIdentifierEnum.COMPANY_SHAREHOLDER.getLabelKey());
  }

  @Override
  public void saveDealShareholdersFundDynamicLinks(AfricinvestEntitySummary summary, AfricinvestEntitySummary companyEntity,
      Company company) {
    Fund relatedFund = fundRepository.findById(summary.getId()).get();
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndFund_IdAndLinkTypeAndTypeIdentifier(
            summary.getId(),
            relatedFund.getId(),
            LinkTypeScopeEnum.SHAREHOLDER.getLabelKey(),
            DynamicLinkTypeIdentifierEnum.COMPANY_SHAREHOLDER.getLabelKey());

    DynamicLink savedFundDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndFund_IdAndLinkTypeAndTypeIdentifier(
            relatedFund.getId(),
            summary.getId(),
            LinkTypeScopeEnum.SHAREHOLDER.getLabelKey(),
            DynamicLinkTypeIdentifierEnum.COMPANY_SHAREHOLDER.getLabelKey());

    if (savedFundDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              relatedFund,
              companyEntity,
              LinkTypeScopeEnum.SHAREHOLDER.getLabelKey(),
              null,
              relatedFund.getName(),
              AfricinvestEntityEnumType.FUND,
              DynamicLinkTypeIdentifierEnum.COMPANY_SHAREHOLDER.getLabelKey());

      dynamicLinkRepo.save(dynamicLink);
    }

    if (savedDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              company,
              summary,
              LinkTypeScopeEnum.SHAREHOLDER.getLabelKey(),
              null,
              company.getName(),
              AfricinvestEntityEnumType.COMPANY,
              DynamicLinkTypeIdentifierEnum.COMPANY_SHAREHOLDER.getLabelKey());
      dynamicLinkRepo.save(dynamicLink);
    }
  }

  @Override
  public void saveDealShareholdersCompanyDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity) {
    iCompanyDynamicLinkService.saveDealCompanyDynamicLinks(summary, company, companyEntity,
        LinkTypeScopeEnum.SHAREHOLDER.getLabelKey(), null, DynamicLinkTypeIdentifierEnum.COMPANY_SHAREHOLDER.getLabelKey());
  }

  @Override
  public void saveDealShareholdersContactDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity) {
    iContactDynamicLinkService.saveCompanyContactDynamicLinks(summary, company, companyEntity,
        LinkTypeScopeEnum.SHAREHOLDER.getLabelKey(), null, DynamicLinkTypeIdentifierEnum.COMPANY_SHAREHOLDER.getLabelKey());
  }

  @Transactional
  @Override
  public ShareholderParametersDto getShareholderParameters() {
    ShareholderParametersDto shareholderParameters = new ShareholderParametersDto();
    shareholderParameters.setTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.SHAREHOLDING_TYPE));
    return shareholderParameters;
  }

  @Override
  @Transactional
  public List<ShareholderDto> getCompanyShareholders(Long id, Integer revisionId)
      throws DealNotFoundException, CompanyNotFoundException {
    List<ShareholderDto> shareholderDtos = new ArrayList<>();
    Deal deal = dealService.findDealFromRepository(id, revisionId);
    if (deal == null) {
      throw new DealNotFoundException();
    } else {
      if (deal.getCompany() == null) {
        throw new CompanyNotFoundException();
      } else {
        ShareholderDto shareholderDto;
        for (Shareholding shareholding : deal.getCompany().getShareholdings()) {
          shareholderDto = companyMapper.shareholdingToShareHolderDto(shareholding);
          shareholderDto.getSubSpvShareholders()
              .addAll(getOrdredSpvShareholdersByShareholding(shareholding));
          shareholderDtos.add(shareholderDto);
        }
      }
    }
    return shareholderDtos;
  }

  @Override
  public List<ShareholderDto> getOrdredSpvShareholdersByShareholding(Shareholding shareholding) {
    List<ShareholderDto> subSpvShareholders = new ArrayList<>();
    if (shareholding.getShareholder() != null
        && AfricinvestEntityEnumType.SPV.equals(shareholding.getShareholder().getType())) {
      List<ShareholdingSPV> subShareholding = spvRepository.findById(
              shareholding.getShareholder().getId()).orElse(null)
          .getShareholdingsSPV();
      HashMap<Long, Date> shareholderIdToRecentDate = new HashMap<>();
      HashMap<Long, ShareholderDto> shareholderToShareholding = new HashMap<>();
      for (ShareholdingSPV shareholdingSpv : subShareholding) {
        if (shareholdingSpv.getDate().getTime() <= shareholding.getDate().getTime()) {
          ShareholderDto shareholdingSPVDto = spvMapper.shareholdingSPVToShareHolderDto(
              shareholdingSpv);
          if (shareholdingSPVDto.getShareholder() == null) {
            shareholdingSPVDto.setShareholder(new AfricinvestEntityDto());
            shareholdingSPVDto.getShareholder().setId(0L);
          }
          Long key = shareholdingSPVDto.getShareholder().getId();
          if (shareholderIdToRecentDate.containsKey(shareholdingSPVDto.getShareholder().getId())) {
            if (shareholdingSPVDto.getDate() > shareholderIdToRecentDate.get(key).getTime()) {
              shareholderIdToRecentDate.put(key, new Date(shareholdingSPVDto.getDate()));
              shareholdingSPVDto.setShareholder(shareholdingSPVDto.getShareholder() != null
                  && shareholdingSPVDto.getShareholder().getId() == 0 ? null
                  : shareholdingSPVDto.getShareholder());
              shareholderToShareholding.put(key, shareholdingSPVDto);
            }
          } else {
            shareholderIdToRecentDate.put(key, shareholdingSpv.getDate());
            shareholdingSPVDto.setShareholder(shareholdingSPVDto.getShareholder() != null
                && shareholdingSPVDto.getShareholder().getId() == 0 ? null
                : shareholdingSPVDto.getShareholder());
            shareholderToShareholding.put(key, shareholdingSPVDto);
          }
        }
      }
      subSpvShareholders = new ArrayList(shareholderToShareholding.values());
    }
    return subSpvShareholders;
  }

  @Override
  @Transactional
  public List<ShareholderDto> getShareholders(Long id) throws CompanyNotFoundException {

    List<ShareholderDto> shareholderDtos = new ArrayList<>();
    Company company = companyRepository.findById(id).orElse(null);
    if (company == null) {
      throw new CompanyNotFoundException();
    } else {
      ShareholderDto shareholderDto;
      for (Shareholding shareholding : company.getShareholdings()) {
        shareholderDto = companyMapper.shareholdingToShareHolderDto(shareholding);
        shareholderDtos.add(shareholderDto);
      }
    }
    return shareholderDtos;
  }

  @Override
  @Transactional
  public ShareholdingStatsDto getCompanyShareholdingStats(Long id, Integer revisionId)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealService.findDealFromRepository(id, revisionId);
    Company company = deal.getCompany();
    ShareholdingStatsDto shareholdingStatsDto = new ShareholdingStatsDto();
    if (deal == null) {
      throw new DealNotFoundException();
    } else {
      if (company == null) {
        throw new CompanyNotFoundException();
      } else {
        ShareholdingStats shareholdingStats = company.getShareholdingStats();
        if (shareholdingStats != null) {
          shareholdingStatsDto = companyMapper.shareholdingStatsToShareholdingStatsDto(
              shareholdingStats);
        }

      }
      updateRemainingShareCount(company, shareholdingStatsDto);
    }
    return shareholdingStatsDto;
  }

  private void updateRemainingShareCount(Company company, ShareholdingStatsDto shareholdingStatsDto) {
    List<Shareholding> latestShareholding = filterLatestShareholders(company.getShareholdings());
    shareholdingStatsDto.setRemainingNumberOfshares(shareholdingStatsDto.getTotalNbOfShares());
    if (latestShareholding != null && !latestShareholding.isEmpty()) {
      for (Shareholding shareholding : latestShareholding) {
        shareholdingStatsDto.setRemainingNumberOfshares(shareholdingStatsDto.getRemainingNumberOfshares() - shareholding.getSharesCount());
      }
    } else {
      shareholdingStatsDto.setRemainingNumberOfshares(shareholdingStatsDto.getTotalNbOfShares());
    }
  }

  public List<Shareholding> filterLatestShareholders(Set<Shareholding> shareholders) {
    if (shareholders.isEmpty()) {
      return Collections.emptyList();
    }

    long maxDateTimestamp = shareholders.stream()
        .mapToLong(sh -> normalizeDate(sh.getDate()).getTime())
        .max()
        .orElse(0);

    Map<Long, Shareholding> latestShareholders = new HashMap<>();

    for (Shareholding shareholder : shareholders) {
      long shDateTimestamp = normalizeDate(shareholder.getDate()).getTime();

      if (shDateTimestamp <= maxDateTimestamp) {
        Long shareholderId = (shareholder.getShareholder() != null)
            ? shareholder.getShareholder().getId()
            : null;

        Shareholding existing = latestShareholders.get(shareholderId);

        if (existing == null) {
          latestShareholders.put(shareholderId, shareholder);
        } else {
          long existingDateTimestamp = normalizeDate(existing.getDate()).getTime();

          if (shDateTimestamp > existingDateTimestamp) {
            latestShareholders.put(shareholderId, shareholder);
          } else if (shDateTimestamp == existingDateTimestamp) {
            if (shareholder.getId() > existing.getId()) {
              latestShareholders.put(shareholderId, shareholder);
            }
          }
        }
      }
    }

    return new ArrayList<>(latestShareholders.values());
  }

  private static Date normalizeDate(Date date) {
    Calendar cal = Calendar.getInstance();
    cal.setTime(date);
    cal.set(Calendar.HOUR_OF_DAY, 0);
    cal.set(Calendar.MINUTE, 0);
    cal.set(Calendar.SECOND, 0);
    cal.set(Calendar.MILLISECOND, 0);
    return cal.getTime();
  }

  @Override
  @Transactional
  public ShareholdingStatsDto getShareholdingStats(Long id) throws CompanyNotFoundException {

    Company company = companyRepository.findById(id).orElse(null);
    ShareholdingStatsDto shareholdingStatsDto = new ShareholdingStatsDto();

    if (company == null) {
      throw new CompanyNotFoundException();
    } else {
      ShareholdingStats shareholdingStats = company.getShareholdingStats();
      if (shareholdingStats != null) {
        shareholdingStatsDto = companyMapper.shareholdingStatsToShareholdingStatsDto(
            shareholdingStats);
      }

    }
    return shareholdingStatsDto;
  }

  @Transactional
  public Long updateTotalNumberOfShares(Long companyId) throws CompanyNotFoundException {
    Company company = companyRepository.findById(companyId).orElse(null);
    Long total = 0L;
    if (company == null) {
      throw new CompanyNotFoundException();
    } else {
      for (Shareholding shareholding : company.getShareholdings()) {
        total += shareholding.getSharesCount();
      }
      company.setTotalNumberOfShares(total);
    }
    return total;
  }

  @Override
  public void deleteShareholding(Long id) {
    Shareholding shareholding = shareholdingRepository.findById(id).orElse(null);
    if (shareholding == null) {
      try {
        this.updateTotalNumberOfShares(shareholding.getCompany().getId());
      } catch (CompanyNotFoundException e) {
        e.printStackTrace();
      }
    }
    auditUtils.activateDealAudit(shareholding.getCompany());
    shareholdingRepository.deleteById(id);
    deleteShareholdingDynamicLink(shareholding);
  }

  public void deleteShareholdingDynamicLink(Shareholding shareholding) {
    Company company = shareholding.getCompany();
    AfricinvestEntitySummary summary = shareholding.getShareholder();
    deleteDynamicLinks(company, summary);
  }

  private void deleteDynamicLinks(Company company, AfricinvestEntitySummary summary) {
    if (company != null && summary != null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        iContactDynamicLinkService.deleteDealContactDynamicLinksWithLinkType(company, summary, LinkTypeScopeEnum.SHAREHOLDER.getLabelKey());
      } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
        iCompanyDynamicLinkService.deleteCompanyDynamicLinksWithLinkType(company, summary, LinkTypeScopeEnum.SHAREHOLDER.getLabelKey());
      } else if (summary.getType().equals(AfricinvestEntityEnumType.FUND)) {
        dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkType(company.getId(), summary.getId(),
            LinkTypeScopeEnum.SHAREHOLDER.getLabelKey());
        dynamicLinkRepo.deleteByFund_IdAndEntitySummary_IdAndLinkType(summary.getId(), company.getId(),
            LinkTypeScopeEnum.SHAREHOLDER.getLabelKey());
      } else if (summary.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
        iInvestorDynamicLinkService.deleteDealInvestorDynamicLinksWithLinkType(company, summary,
            LinkTypeScopeEnum.SHAREHOLDER.getLabelKey());
      }
    }
  }

  @Transactional
  @Override
  public ShareholderDto saveShareholder(Long companyId, ShareholderDto shareholderDto,
      List<Long> ids)
      throws CompanyNotFoundException {
    Company company = companyRepository.findById(companyId).orElse(null);
    if (company != null) {
      Shareholding savedshareholding = null;
      Shareholding shareholdingDom = companyMapper.shareholderDtoToShareholder(shareholderDto);
      if (shareholderDto.getId() != null) {
        Shareholding shareholding = shareholdingRepository.findById(shareholderDto.getId())
            .orElse(null);
        if (!shareholderDto.getDate().equals(shareholding.getDate().getTime())) {
          shareholdingDom.setId(null);
        }
      }
      shareholdingDom.setCompany(company);
      savedshareholding = shareholdingRepository.save(shareholdingDom);

      savedshareholding.getDocuments().clear();
      if (shareholderDto.getDocuments() != null) {
        List<Document> documents = new ArrayList<>();
        Document document;
        for (DocumentDto documentDto : shareholderDto.getDocuments()) {
          document = documentService.removeStagingTagFromDocument(documentDto);
          documents.add(document);
        }
        savedshareholding.getDocuments().addAll(documents);
        savedshareholding = shareholdingRepository.save(savedshareholding);
      }

      List<Shareholding> shareholders = CollectionUtils.toList(
          shareholdingRepository.findAllById(ids));
      shareholdingRepository.deleteAll(shareholders);
      ShareholderDto shareholderToReturn = companyMapper.shareholdingToShareHolderDto(
          savedshareholding);
      shareholderToReturn.setShareholder(shareholderDto.getShareholder());
      return shareholderToReturn;

    } else {
      throw new CompanyNotFoundException();
    }

  }

  @Override
  @Transactional
  public Long getTotalNumberOfSharesByCompany(Long companyId, Date calculationDate,
      DataFetchModeEnum fetchMode) {
    Long totalNumberOfShares = 0l;
    if (fetchMode.equals(DataFetchModeEnum.DB) && calculationDate != null) {
      List<Shareholding> shareholdingList = shareholdingRepository.findByCompanyIdAndDateLessThanEqual(
          companyId,
          calculationDate);
      Map<AfricinvestEntitySummary, Shareholding> lastShareholdingMap = new HashMap<>();
      Shareholding lastShareholdingOfOtherShareholders = null;
      for (Shareholding shareholding : shareholdingList) {
        if (shareholding.getShareholder() == null) {
          if (lastShareholdingOfOtherShareholders == null) {
            lastShareholdingOfOtherShareholders = shareholding;
          } else if (shareholding.getDate().getTime()
              >= lastShareholdingOfOtherShareholders.getDate()
              .getTime()) {
            lastShareholdingOfOtherShareholders = shareholding;
          }
        } else {
          if (lastShareholdingMap.get(shareholding.getShareholder()) == null) {
            lastShareholdingMap.put(shareholding.getShareholder(), shareholding);
          } else if (shareholding.getDate().getTime() >= lastShareholdingMap.get(
                  shareholding.getShareholder())
              .getDate().getTime()) {
            lastShareholdingMap.put(shareholding.getShareholder(), shareholding);
          }
        }

      }

      for (Shareholding sh : lastShareholdingMap.values()) {
        totalNumberOfShares += sh.getSharesCount();
      }
      if (lastShareholdingOfOtherShareholders != null) {
        totalNumberOfShares += lastShareholdingOfOtherShareholders.getSharesCount();
      }
    } else {
      if (reportingMapInitService.getSharesByCompanyMap().get(companyId) != null) {
        totalNumberOfShares = reportingMapInitService.getSharesByCompanyMap().get(companyId);
      }
    }
    return totalNumberOfShares;
  }

  @Override
  @Transactional
  public Long getNumberOfSharesByComanyAndShareholder(Long companyId, Long ShareholderId,
      Date calculationDate,
      DataFetchModeEnum fetchMode) {
    Long totalNumberOfShares = 0l;
    Shareholding shareholding = fetchMode.equals(DataFetchModeEnum.DB) && calculationDate != null
        ? shareholdingRepository.findFirstByCompanyIdAndShareholderIdAndDateLessThanEqualOrderByDateDesc(
        companyId, ShareholderId, calculationDate)
        : getFirstShareholdingByCompanyAndShareholder(companyId, ShareholderId);
    if (shareholding != null) {
      totalNumberOfShares = shareholding.getSharesCount();
    }
    return totalNumberOfShares;

  }

  private Shareholding getFirstShareholdingByCompanyAndShareholder(Long companyId,
      Long ShareholderId) {
    ShareholdingDto shareholdingDto = new ShareholdingDto(companyId, ShareholderId);
    return reportingMapInitService.getShareholdingMap().get(shareholdingDto);

  }

  /**
   *
   **/
  @Transactional
  @Override
  public DocumentDto saveShareholderDocument(Long companyId, DocumentDto documentDto)
      throws CompanyNotFoundException {
    Company company = companyRepository.findById(companyId).orElse(null);
    if (company != null) {
      Document document = documentRepository.findById(documentDto.getId()).orElse(null);
      document.setDocDate(documentDto.getDocDate());
      document.setName(documentDto.getName());
      document.setDescription(documentDto.getDescription());
      document.setShareholdingCompany(company);
      document.setStaging(false);
      document.setDocumentSource(documentMapper.documentSourceDtoToDocumentSource(documentDto.getDocumentSource()));
      document = documentRepository.save(document);
      return documentMapper.documentToDocumentDto(document);
    } else {
      throw new CompanyNotFoundException();
    }

  }

  @Override
  public List<DocumentDto> getShareholderDocuments(Long id) throws CompanyNotFoundException {
    Company company = companyRepository.findById(id).orElse(null);
    List<Document> documents = documentRepository.findByShareholdingCompany(company);
    List<DocumentDto> documentsDto = new ArrayList<>();
    for (Document document : documents) {
      documentsDto.add(documentMapper.documentToDocumentDto(document));
    }
    return documentsDto;
  }

  @Override
  public DocumentDto saveAffiliateDocument(Long companyId, DocumentDto documentDto)
      throws CompanyNotFoundException {
    Company company = companyRepository.findById(companyId).orElse(null);
    if (company != null) {
      Document document = documentService.removeStagingTagFromDocument(documentDto);
      document.setDocDate(documentDto.getDocDate());
      document.setAffiliateCompany(company);
      document = documentRepository.save(document);
      return documentMapper.documentToDocumentDto(document);
    } else {
      throw new CompanyNotFoundException();
    }

  }

  @Override
  public List<DocumentDto> getAffiliateDocuments(Long id) throws CompanyNotFoundException {
    Company company = companyRepository.findById(id).orElse(null);
    List<Document> documents = documentRepository.findByAffiliateCompany(company);
    List<DocumentDto> documentsDto = new ArrayList<>();
    for (Document document : documents) {
      documentsDto.add(documentMapper.documentToDocumentDto(document));
    }
    return documentsDto;
  }


}
