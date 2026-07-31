package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.FundContactCheckDto;
import com.africinvest.erp.dto.fund.FundContactsDto;
import com.africinvest.erp.dto.fund.FundContactsParametersDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.fund.FundContactsRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.service.Crm.IContactParameterService;
import com.africinvest.erp.service.DynamicLink.IFundContactDynamicLinkService;
import com.africinvest.erp.service.Fund.IFundContactsService;
import com.africinvest.erp.service.Investor.IInvestorService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundContactsServiceImpl implements IFundContactsService {

  public static final int PAGE_SIZE = 20;
  private final InvestorRepository investorRepo;
  private final InvestorVehicleRepository investorVehicleRepository;
  private final IParameterTypesService parameterTypesService;
  private final FundContactsRepository fundContactsRepo;
  private final FundRepository fundRepository;
  private final FundContactsMapper fundContactMapper;
  private final IInvestorService investorService;
  private final InvestorMapper investorMapper;
  private final ContactRepository contactRepo;
  private final FundMapper fundMapper;
  private final IContactParameterService contactParameterService;
  private final ContactMapper contactMapper;
  private final InvestorVehicleMapper investorVehicleMapper;
  private final DynamicLinkRepository dynamicLinkRepo;
  private final IFundContactDynamicLinkService fundContactDynamicLinkService;

  @Override
  @Transactional
  public FundContactsParametersDto getFundContactsParameters() {
    FundContactsParametersDto param = new FundContactsParametersDto();
    param.setContactTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_TYPE));
    param.setEmployedByList(contactParameterService.getCompanyiesAndInvestorsAndOtherCompanies());
    List<InvestorDto> investors = investorService.getInvestors();
    for (InvestorDto investor : investors) {
      param
          .getInvestors()
          .add(
              investorMapper.investorToInvestorNameDto(
                  investorMapper.investorDtoToInvestor(investor)));
    }
    List<Contact> contacts;
    contacts = contactRepo.findAll();
    for (Contact contact : contacts) {
      param.getContacts().add(contactMapper.contactToContactNameDto(contact));
    }
    return param;
  }

  @Override
  @Transactional
  public FundContactsDto saveFundContacts(FundContactsDto fundContact) {
    if (fundContact.getInvestor() != null) {
      Investor investor = investorRepo.findById(fundContact.getInvestor().getId()).orElse(null);
      investor.setAuditField(!investor.getAuditField());
    }
    if (fundContact.getInvestorVehicle() != null) {
      InvestorVehicle investorVehicle =
          investorVehicleRepository.findById(fundContact.getInvestorVehicle().getId()).orElse(null);
      investorVehicle.setAuditField(!investorVehicle.getAuditField());
    }
    if (fundContact.getFund() != null) {
      Fund fund = fundRepository.findById(fundContact.getFund().getId()).orElse(null);
      fund.setAuditField(!fund.isAuditField());
    }
    FundContacts fundContactsDom = fundContactMapper.fundContactsDtoToFundContacts(fundContact);
    if (fundContactsDom.getId() != null) {
      fundContactsDom = fundContactsRepo.findById(fundContactsDom.getId()).orElse(null);
      if (fundContact.getInvestor() != null) {
        fundContactsDom.setInvestor(
            investorMapper.investorNameDtoToInvestor(fundContact.getInvestor()));
      }
      if (fundContact.getFund() != null) {
        fundContactsDom.setFund(fundMapper.fundNameDtoToFund(fundContact.getFund()));
      }
      if (fundContact.getInvestorVehicle() != null) {
        fundContactsDom.setVehicle(
            investorVehicleMapper.investorVehicleDtoToInvestorVehicle(
                fundContact.getInvestorVehicle()));
      }
    } else {
      fundContactsDom.setCreationDate(new Date());
    }
    fundContactsDom = fundContactsRepo.save(fundContactsDom);
    fundContactsDom.setAcMember(
        fundContact.getAcMember().stream().map(contactMapper::contactNameDtoToContact).collect(Collectors.toList()));

    fundContactsDom.setAdministration(
        fundContact.getAdministration().stream().map(contactMapper::contactNameDtoToContact).collect(Collectors.toList()));

    fundContactsDom.setCapitalCalls(
        fundContact.getCapitalCalls().stream().map(contactMapper::contactNameDtoToContact).collect(Collectors.toList()));

    fundContactsDom.setLegal(
        fundContact.getLegal().stream().map(contactMapper::contactNameDtoToContact).collect(Collectors.toList()));

    fundContactsDom.setMonitoring(
        fundContact.getMonitoring().stream().map(contactMapper::contactNameDtoToContact).collect(Collectors.toList()));

    fundContactsDom.setProxyAcMember(
        fundContact.getProxyAcMember().stream().map(contactMapper::contactNameDtoToContact).collect(Collectors.toList()));

    fundContactsDom.setSignatory(
        fundContact.getSignatory().stream().map(contactMapper::contactNameDtoToContact).collect(Collectors.toList()));

    fundContactsDom.setFundRaising(
        fundContact.getFundRaising().stream().map(contactMapper::contactNameDtoToContact).collect(Collectors.toList()));

    FundContacts savedFundContacts = fundContactsRepo.save(fundContactsDom);

    Thread newThread =
        new Thread(
            () -> {
              Fund fund = fundRepository.getById(fundContact.getFund().getId());
              createDynamicLinkForFundContacts(savedFundContacts, fundContact, fund);
            });
    newThread.start();
    return fundContactMapper.fundContactsToFundContactsDto(savedFundContacts);
  }

  @Override
  public void createDynamicLinkForFundContacts(
      FundContacts savedfundContacts, FundContactsDto fundContactsDto, Fund fund) {

    this.fundContactDynamicLinkService.createDynamicLinkForContactsAndFundAndInvestor(fundContactsDto, savedfundContacts,
        savedfundContacts.getAcMember(), savedfundContacts.getInvestor(), fund, LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
        LinkTypeEnum.AC_MEMBER.getLabelKey(), this.fundContactDynamicLinkService.getEntityForContact(fundContactsDto),
        "LinkTypeEnum.AC_MEMBER.Contact", this.fundContactDynamicLinkService.getEntityTypeEnumForContact());

    this.fundContactDynamicLinkService.createDynamicLinkForContactsAndFundAndInvestor(fundContactsDto, savedfundContacts,
        savedfundContacts.getFundRaising(), savedfundContacts.getInvestor(), fund, LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
        LinkTypeEnum.FUNDRAISING.getLabelKey(), this.fundContactDynamicLinkService.getEntityForContact(fundContactsDto),
        "LinkTypeEnum.FUNDRAISING.Contact", this.fundContactDynamicLinkService.getEntityTypeEnumForContact());

    this.fundContactDynamicLinkService.createDynamicLinkForContactsAndFundAndInvestor(fundContactsDto, savedfundContacts,
        savedfundContacts.getAdministration(), savedfundContacts.getInvestor(), fund, LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
        LinkTypeEnum.ADMINISTRATION.getLabelKey(), this.fundContactDynamicLinkService.getEntityForContact(fundContactsDto),
        "LinkTypeEnum.ADMINISTRATION.Contact", this.fundContactDynamicLinkService.getEntityTypeEnumForContact());

    this.fundContactDynamicLinkService.createDynamicLinkForContactsAndFundAndInvestor(fundContactsDto, savedfundContacts,
        savedfundContacts.getLegal(), savedfundContacts.getInvestor(), fund, LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
        LinkTypeEnum.LEGAL.getLabelKey(), this.fundContactDynamicLinkService.getEntityForContact(fundContactsDto),
        "LinkTypeEnum.LEGAL.Contact", this.fundContactDynamicLinkService.getEntityTypeEnumForContact());

    this.fundContactDynamicLinkService.createDynamicLinkForContactsAndFundAndInvestor(fundContactsDto, savedfundContacts,
        savedfundContacts.getMonitoring(), savedfundContacts.getInvestor(), fund, LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
        LinkTypeEnum.MONITORING.getLabelKey(), this.fundContactDynamicLinkService.getEntityForContact(fundContactsDto),
        "LinkTypeEnum.MONITORING.Contact", this.fundContactDynamicLinkService.getEntityTypeEnumForContact());

    this.fundContactDynamicLinkService.createDynamicLinkForContactsAndFundAndInvestor(fundContactsDto, savedfundContacts,
        savedfundContacts.getSignatory(), savedfundContacts.getInvestor(), fund, LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
        LinkTypeEnum.SIGNATORY.getLabelKey(), this.fundContactDynamicLinkService.getEntityForContact(fundContactsDto),
        "LinkTypeEnum.SIGNATORY.Contact", this.fundContactDynamicLinkService.getEntityTypeEnumForContact());

    this.fundContactDynamicLinkService.createDynamicLinkForContactsAndFundAndInvestor(fundContactsDto, savedfundContacts,
        savedfundContacts.getProxyAcMember(), savedfundContacts.getInvestor(), fund, LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
        LinkTypeEnum.PROXY_AC_MEMBER.getLabelKey(), this.fundContactDynamicLinkService.getEntityForContact(fundContactsDto),
        "LinkTypeEnum.PROXY_AC_MEMBER.Contact", this.fundContactDynamicLinkService.getEntityTypeEnumForContact());

    this.fundContactDynamicLinkService.createDynamicLinkForContactsAndFundAndInvestor(fundContactsDto, savedfundContacts,
        savedfundContacts.getCapitalCalls(), savedfundContacts.getInvestor(), fund, LinkTypeScopeEnum.FUND_GOVERNANCE.getLabelKey(),
        LinkTypeEnum.CAPITAL_CALLS.getLabelKey(), this.fundContactDynamicLinkService.getEntityForContact(fundContactsDto),
        "LinkTypeEnum.CAPITAL_CALLS.Contact", this.fundContactDynamicLinkService.getEntityTypeEnumForContact());
  }

  @Override
  @Transactional
  public FundContactsDto getFundContactsById(Long fundContactId, Integer revisionNumber) {
    FundContacts fundContact = this.findFundContactsFromRepository(fundContactId, revisionNumber);
    return fundContactMapper.fundContactsToFundContactsDto(fundContact);
  }

  private List<FundContacts> findAllFundContacts(PageRequest page) {
    return fundContactsRepo.findByOrderByCreationDateDesc(page).getContent();
  }

  private FundContacts findFundContactsFromRepository(Long fcId, Integer revisionNumber) {
    FundContacts fundContacts;
    if (revisionNumber == null) {
      fundContacts = fundContactsRepo.findById(fcId).orElse(null);
    } else {
      fundContacts = fundContactsRepo.findRevision(fcId, revisionNumber).get().getEntity();
    }
    return fundContacts;
  }

  @Override
  @Transactional
  public ResultListWrapper<FundContactsDto> getFundContactsPage(int pageNumber) {
    List<FundContacts> fundContacts = findAllFundContacts(PageRequest.of(pageNumber - 1, PAGE_SIZE));
    List<FundContactsDto> fundContactsDto = new ArrayList<>();
    for (FundContacts fundContact : fundContacts) {
      fundContactsDto.add(fundContactMapper.fundContactsToFundContactsDto(fundContact));
    }
    Long count = fundContactsRepo.count();
    return new ResultListWrapper<>(count, fundContactsDto);
  }

  @Override
  @Transactional
  public ResultListWrapper<FundContactsDto> getFundContactsByFundId(
      Long id, Integer revisionId, int pageNumber) {
    List<FundContacts> fundContacts =
        findFundContactsByFundIdFromRepository(id, revisionId, pageNumber, PAGE_SIZE);
    List<FundContactsDto> fundContactsDto = new ArrayList<>();
    for (FundContacts fund : fundContacts) {
      fundContactsDto.add(fundContactMapper.fundContactsToFundContactsDto(fund));
    }
    Long count = countFundContacts(id, revisionId);
    return new ResultListWrapper<>(count, fundContactsDto);
  }

  private List<FundContacts> findFundContactsByFundIdFromRepository(
      Long id, Integer revisionId, int pageNumber, int pageSize) {
    if (revisionId == null) {
      return fundContactsRepo.findByFundIdOrderByCreationDateDesc(
          id, PageRequest.of(pageNumber - 1, pageSize));
    } else {
      return fundRepository.findFundFundContactsAtSpecificRevision(
          id, revisionId, pageNumber, pageSize); // pagination
    }
  }

  private Long countFundContacts(Long id, Integer revisionId) {
    if (revisionId == null) {
      return fundContactsRepo.countByFund(id);
    } else {
      return fundRepository.countFundFundContactsAtSpecificRevision(id, revisionId);
    }
  }

  @Override
  @Transactional
  public ResultListWrapper<FundContactsDto> getFundContactsByInvestorId(
      Long investorId, Integer revisionId, int page, int itemPerPage) {
    List<FundContacts> contacts =
        findFundContactsByInvestorIdFromRepository(investorId, revisionId, page, itemPerPage);
    List<FundContactsDto> dto = new ArrayList<>();
    for (FundContacts contact : contacts) {
      dto.add(fundContactMapper.fundContactsToFundContactsDto(contact));
    }
    Long count = countByInvestorId(investorId, revisionId);
    return new ResultListWrapper<>(count, dto);
  }

  @Override
  @Transactional
  public ResultListWrapper<FundContactsDto> getFundContactsByInvestorVehicleId(
      Long investorVehicleId, Integer revisionId, int page, int itemPerPage) {
    List<FundContacts> contacts =
        findFundContactsByInvestorVehicleIdFromRepository(
            investorVehicleId, revisionId, page, itemPerPage);
    List<FundContactsDto> dto = new ArrayList<>();
    for (FundContacts contact : contacts) {
      dto.add(fundContactMapper.fundContactsToFundContactsDto(contact));
    }
    Long count = countByInvestorVehicleId(investorVehicleId, revisionId);
    return new ResultListWrapper<>(count, dto);
  }

  private List<FundContacts> findFundContactsByInvestorIdFromRepository(
      Long investorId, Integer revisionId, int page, int itemPerPage) {
    if (revisionId == null) {
      return fundContactsRepo
          .findByInvestorId(investorId, PageRequest.of(page - 1, itemPerPage))
          .getContent();
    } else {
      return investorRepo.findInvestorFundContactsAtSpecificRevision(
          investorId, revisionId, page, itemPerPage);
    }
  }

  private List<FundContacts> findFundContactsByInvestorVehicleIdFromRepository(
      Long investorVehicleId, Integer revisionId, int page, int itemPerPage) {
    if (revisionId == null) {
      return fundContactsRepo
          .findByVehicleId(investorVehicleId, PageRequest.of(page - 1, itemPerPage))
          .getContent();
    } else {
      return investorRepo.findInvestorVehicleFundContactsAtSpecificRevision(
          investorVehicleId, revisionId, page, itemPerPage);
    }
  }

  private Long countByInvestorId(Long investorId, Integer revisionId) {
    if (revisionId == null) {
      return fundContactsRepo.countByInvestorId(investorId);
    } else {
      return investorRepo.countInvestorFundContactsAtSpecificRevision(investorId, revisionId);
    }
  }

  private Long countByInvestorVehicleId(Long investorVehicleId, Integer revisionId) {
    if (revisionId == null) {
      return fundContactsRepo.countByInvestorId(investorVehicleId);
    }
    return null;
  }

  @Override
  public ResultListWrapper<FundContactsDto> getDeletedFundContactsByFundId(
      Long fundId, Integer revisionNumber) {
    List<FundContacts> fundContacts =
        fundRepository.findDeletedFundContacts(fundId, revisionNumber);
    List<FundContactsDto> fundContactsDto = new ArrayList<>();
    for (FundContacts fund : fundContacts) {
      fundContactsDto.add(fundContactMapper.fundContactsToFundContactsDto(fund));
    }
    Long count = fundContacts.stream().count();
    return new ResultListWrapper<>(count, fundContactsDto);
  }

  @Override
  public void deleteFundContact(long id) {
    this.dynamicLinkRepo.deleteAllByFundContacts_Id(id);
    FundContacts fundContact = fundContactsRepo.findById(id).orElse(null);
    fundContactsRepo.delete(fundContact);
  }

  @Override
  @Transactional
  public FundContactsDto saveFundContacts(Long investorId, FundContactsDto contact) {
    InvestorNameDto investor =
        investorMapper.investorToInvestorNameDto(investorRepo.findById(investorId).orElse(null));
    contact.setInvestor(investor);
    return saveFundContacts(contact);
  }

  @Override
  @Transactional
  public Boolean checkFundContactExistence(FundContactCheckDto fundContactCheckDto) {
    int fundContactsCount = 0;
    List<FundContacts> fundContactsList = fundContactsRepo.findAllByFundIdAndInvestorId(fundContactCheckDto.getFundId(),
        fundContactCheckDto.getInvestorId());
    if (fundContactCheckDto.getInvestorVehicleId() == null) {
      fundContactsCount = (int) fundContactsList.stream().filter(fundContact -> fundContact.getVehicle() == null).count();
    } else {
      fundContactsCount = (int) fundContactsList.stream().filter(fundContact ->
          fundContact.getVehicle() != null && fundContact.getVehicle().getId().equals(fundContactCheckDto.getInvestorVehicleId())).count();
    }
    return fundContactsCount > 0;
  }
}
