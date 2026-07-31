package com.africinvest.erp.service.impl.spv;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.BankAccountMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.SPVMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.FinancialSPV;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.domain.shareholding.ShareholdingEventHeader;
import com.africinvest.erp.domain.shareholding.ShareholdingSPV;
import com.africinvest.erp.domain.shareholding.ShareholdingSPVStats;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.dto.shareholding.ShareholderDto;
import com.africinvest.erp.dto.spv.*;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.FinancialSPVRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.dealAndCompanyOpportunity.DealOpportunityRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.investor.BankAccountRepository;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.repository.shareholding.*;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.spv.ISPVService;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SPVServiceImpl implements ISPVService {


  private final List<String> searchFields = new ArrayList<>(
      Arrays.asList("authorizedSignatories.name", "directors.name",
          "shortName", "juridiction", "deals.company.name"));

  private final SPVMapper spvMapper;

  private final SPVRepository spvRepository;

  private final ShareholdingSPVRepository shareholdingSpvRepository;

  private final ShareholderRepository shareholderRepository;

  private final ShareholdingSPVStatsRepository shareholdingSpvStatsRepository;

  private final BankAccountRepository bankAccountRepository;

  private final FinancialSPVRepository financialSpvRepository;

  private final DocumentRepository documentRepository;

  private final DealRepository dealRepository;

  private final IParameterService parameterService;

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  private final ShareholdingEventHeaderRepository shareholdingEventHeaderRepository;

  private final IAfricinvestEntityService africinvestEntityService;

  private final ShareholdingRecordRepository shareholdingRecordRepository;

  private final ShareholdingEventRepository shareholdingEventRepository;

  private final ShareholdingSimpleParameterRepository shareholdingSimpleParameterRepository;

  private final ShareholdingCapitalIncreaseParameterRepository shareholdingCapitalIncreaseParameterRepository;

  private final LoanRepository loanRepository;

  private final BankAccountMapper bankAccountMapper;

  private final DealOpportunityRepository dealOpportunityRepository;

  private final IDocumentService documentService;

  private final DocumentMapper documentMapper;

  @Override
  @Transactional
  public ResultListWrapper<SPVGridDto> getSpvPage(PageRequest page,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(searchFields);
    Specification<SPV> specification = Specification.where(
        new EntitySpecification<SPV>(specificationConfig));
    List<SPV> spvList = spvRepository.findAll(specification, page).getContent();
    List<SPVGridDto> spvsDto = new ArrayList<>();
    for (SPV spv : spvList) {
      spvsDto.add(spvMapper.spvToSPVGridDto(spv));
    }
    Long count = spvRepository.count(specification);
    return new ResultListWrapper<>(count, spvsDto);
  }

  @Override
  @Transactional
  public ResultListWrapper<SPVGridDto> getSPVPage(int pageNumber, int itemPerPage) {
    List<SPV> spvs = spvRepository.findAll(PageRequest.of(pageNumber - 1, itemPerPage)).getContent();
    List<SPVGridDto> spvsDto = new ArrayList<>();
    for (SPV spv : spvs) {
      spvsDto.add(spvMapper.spvToSPVGridDto(spv));
    }
    Long count = spvRepository.count();
    return new ResultListWrapper<>(count, spvsDto);
  }

  @Override
  @Transactional
  public SPVDetailsDto saveSPV(SPVDetailsDto spvDetails) {
    SPV spv = spvMapper.spvDetailsDtoToSPV(spvDetails);
    if (spvDetails.getId() != null) {
      SPV spvDom = spvRepository.findById(spvDetails.getId()).orElse(null);
      spv.setCreationDate(spvDom.getCreationDate());
    } else {
      spv.setCreationDate(new Date());
    }
    spv = spvRepository.save(spv);
    if (spvDetails.getBankAccounts() != null) {
      spv.getBankAccounts().clear();
      BankAccount bankAccount;
      for (BankAccountDto bankAccountDto : spvDetails.getBankAccounts()) {
        bankAccount = bankAccountMapper.bankAccountDtoToBankAccount(bankAccountDto);
        bankAccount.setSpv(spv);
        bankAccount = bankAccountRepository.save(bankAccount);
        spv.getBankAccounts().add(bankAccount);
      }
    }
    if (spvDetails.getDocuments() != null) {
      spv.getDocuments().clear();
      for (DocumentDto documentDto : spvDetails.getDocuments()) {
        Document document = documentRepository.findById(documentDto.getId()).orElse(null);
        document.setDocumentSource(documentMapper.documentSourceDtoToDocumentSource(documentDto.getDocumentSource()));
        documentService.removeStagingTagFromDocument(document);
        spv.getDocuments().add(document);
      }
    }
    spv = spvRepository.save(spv);
    AfricinvestEntitySummary spvSummary = new AfricinvestEntitySummary(spv.getId(),
        spv.getShortName(),
        AfricinvestEntityEnumType.SPV, "SPV");
    spvSummary.setAfricinvestEntity(spv);
    africinvestEntitySummaryRepository.save(spvSummary);
    return spvMapper.spvToSPVDetailsDto(spv);
  }

  @Override
  public SPVParameterDto getSPVParameters() {
    SPVParameterDto spvParameter = new SPVParameterDto();
    spvParameter.setRegions(parameterService.getRegions());
    spvParameter.setCurrencies(parameterService.getCurrencies());
    return spvParameter;
  }

  @Override
  @Transactional
  public SPVDetailsDto getSpvDetails(Long id) {
    SPV spv = spvRepository.findById(id).orElse(null);
    return spvMapper.spvToSPVDetailsDto(spv);
  }

  @Override
  @Transactional
  public List<SPVNameDto> getSpvList() {
    List<SPV> spvList = spvRepository.findByOrderByCreationDateDesc();
    List<SPVNameDto> spvNameDto = new ArrayList<>();
    for (SPV spv : spvList) {
      spvNameDto.add(spvMapper.spvToSPVNameDto(spv));
    }
    return spvNameDto;
  }


  @Override
  public void deleteSpv(Long id) {
    SPV spv = spvRepository.findById(id).orElse(null);
    bankAccountRepository.deleteAll(spv.getBankAccounts());
    shareholdingSpvRepository.deleteAll(spv.getShareholdingsSPV());
    deleteSpvsShareholders(spv);
    documentRepository.deleteAll(spv.getDocuments());
    updateShareholdingEventHeader(spv);
    shareholdingSimpleParameterRepository.updateOnAEDelete(spv.getId());
    loanRepository.updateSpvBeforeDelete(spv.getId());
    dealOpportunityRepository.dissociateSPV(spv.getId());
    africinvestEntityService.deleteAfricinvestEntity(spv);
  }


  public void deleteSpvsShareholders(SPV spv) {
    spv.getShareholdingEvents("spv").forEach(
        shareholdingEvent -> {
          shareholdingRecordRepository.deleteByShareholdingEvent(shareholdingEvent);
          shareholdingSimpleParameterRepository.deleteByHeader(shareholdingEvent.getHeader());
          shareholdingCapitalIncreaseParameterRepository.deleteByHeader(
              shareholdingEvent.getHeader());
        }
    );
    shareholdingEventRepository.deleteBySpv(spv);
    shareholderRepository.deleteBySpv_Id(spv.getId());
  }

  public void updateShareholdingEventHeader(SPV spv) {
    List<ShareholdingEventHeader> shareholdingEventHeaders = shareholdingEventHeaderRepository.findShareholdingEventHeadersByTransferTo_IdOrTransferFrom_Id(
        spv.getId(), spv.getId());
    shareholdingEventHeaders.forEach(shareholdingEventHeader -> {
      if (shareholdingEventHeader.getTransferFrom().getId().equals(spv.getId())) {
        shareholdingEventHeader.setTransferFrom(null);
      } else {
        shareholdingEventHeader.setTransferTo(null);
      }
    });
    shareholdingEventHeaderRepository.saveAll(shareholdingEventHeaders);
  }


  @Override
  public SPVDetailsDto getSpvRevisionDetails(Long id, Integer revisionNumber) {
    SPV spv;
    if (revisionNumber == null) {
      spv = spvRepository.findById(id).orElse(null);
    } else {
      spv = spvRepository.findRevision(id, revisionNumber).get().getEntity();
    }
    return spvMapper.spvToSPVDetailsDto(spv);
  }

  @Override
  public FinancialSPVDto getFinancialSpvRevisionDetails(Long id, Integer revisionNumber) {
    FinancialSPV financial;
    if (revisionNumber == null) {
      financial = financialSpvRepository.findById(id).orElse(null);
    } else {
      financial = financialSpvRepository.findRevision(id, revisionNumber).get().getEntity();
    }
    return spvMapper.financialSPVToFinancialSPVDto(financial);
  }

  @Override
  public ShareholderDto getShareholdingSpvRevisionDetails(Long id, Integer revisionNumber) {
    ShareholdingSPV financial;
    if (revisionNumber == null) {
      financial = shareholdingSpvRepository.findById(id).orElse(null);
    } else {
      financial = shareholdingSpvRepository.findRevision(id, revisionNumber).get().getEntity();
    }
    return spvMapper.shareholdingSPVToShareHolderDto(financial);
  }

  @Override
  public ShareholdingSPVStatsDto getShareholdingStatsRevisionDetails(Long id,
      Integer revisionNumber) {
    ShareholdingSPVStats shareholdingSPVStats;
    if (revisionNumber == null) {
      shareholdingSPVStats = shareholdingSpvStatsRepository.findById(id).orElse(null);
    } else {
      shareholdingSPVStats = shareholdingSpvStatsRepository.findRevision(id, revisionNumber).get()
          .getEntity();
    }
    return spvMapper.shareholdingSPVStatsToShareholdingSpvStatsDto(shareholdingSPVStats);
  }


}
