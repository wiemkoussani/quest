package com.africinvest.erp.service.impl.Commons;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ChatMapper;
import com.africinvest.erp.converters.mappers.DealOverviewMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.AlertAssigneeDto;
import com.africinvest.erp.dto.commons.MessageReceiverDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.AssigneeTypeEnum;
import com.africinvest.erp.enumerations.FundShareholdingTypeEnum;
import com.africinvest.erp.exception.AfricinvestEntityNotFoundException;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsAfricinvestEntitySummaryAlertRelatedSpecification;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsAfricinvestEntitySummarySpecification;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsFundSpecification;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.ConflictedOutlookContactRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.parameter.OfficeRepository;
import com.africinvest.erp.repository.specification.AfricinvestEntitySummarySpecification;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Commons.IAfricinvestEntityDealService;
import com.africinvest.erp.service.Commons.IAfricinvestEntitySearsh;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.impl.Fund.FundUtilsService;
import com.africinvest.erp.service.impl.accessRights.AccessRightsSpecificationService;
import com.africinvest.erp.threads.Commons.AfricinvestEntitySearshThread;
import com.africinvest.utils.SpecificationUtilsService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AfricinvestEntityServiceImpl implements IAfricinvestEntityService {

  private final AfricinvestEntityRepository africinvestEntityRepository;
  private final IAfricinvestEntitySearsh africinvestEntitySearsh;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final CompanyRepository companyRepository;
  private final OfficeRepository officeRepository;
  private final DealRepository dealRepository;
  private final AIUserRepository aiuserRepository;
  private final ContactRepository contactRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final ChatMapper chatMapper;
  private final DealOverviewMapper dealOverviewMapper;
  private final IAccessRightsSpecificationService accessRightsEntityService;
  private final InvestorRepository investorRepository;
  private final FundUtilsService fundUtilsService;
  private final ConflictedOutlookContactRepository conflictedOutlookContactRepository;
  private final IAfricinvestEntityDealService africinvestEntityDealService;
  private final AccessRightsSpecificationService accessRightsSpecificationService;
  private final SpecificationUtilsService specificationUtilsService;


  @Override
  public AfricinvestEntityDto getAfricinvestEntity(Long id) throws AfricinvestEntityNotFoundException {
    AfricinvestEntitySummary africinvestEntity = africinvestEntitySummaryRepository.findById(id).orElse(null);
    if (africinvestEntity != null) {
      return africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(africinvestEntity);
    } else {
      throw new AfricinvestEntityNotFoundException();
    }
  }

  @Override
  public List<AfricinvestEntityDto> getEntitySummariesByTypes(String searchTerm, List<AfricinvestEntityEnumType> types) {
    return getEntitySummariesByTypesAndSubtype(searchTerm, types, null, null, true);
  }

  @Override
  public List<AfricinvestEntityDto> getEntitySummariesByTypesNoAccessRights(String searchTerm, List<AfricinvestEntityEnumType> types) {
    return getEntitySummariesByTypesAndSubtype(searchTerm, types, null, null, false);
  }


  public List<AfricinvestEntityDto> getEntitySummariesByTypesAndSubtype(String searchTerm, List<AfricinvestEntityEnumType> types,
      List<String> subtypes, Boolean inSubtype, boolean includeAccessRights) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<AfricinvestEntitySummary> entitySpecification = Specification.where(
        new EntitySpecification<>(new AfricinvestEntitySummarySpecification(types, null, subtypes, searchTerm, true, inSubtype),
            specificationConfig));
    if (includeAccessRights) {
      entitySpecification = entitySpecification.and(accessRightsEntityService.getAfricinvestEntitySummarySpecification(types));
    }
    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findAll(entitySpecification);
    for (AfricinvestEntitySummary aeSummary : entities) {
      result.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary));
    }
    Collections.sort(result, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()) >= 0 ? 1 : -1);
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getEntitySummariesByFundAndTypes(Long fundId, boolean isDebtFilterEnabled, String word,
      List<AfricinvestEntityEnumType> types) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<FundShareholding> fundShareholdings = fundUtilsService.findFundShareholdingsAtSpecificRevision(fundId, null);
    List<Long> investorShareholdingsIds;
    if (isDebtFilterEnabled) {
      investorShareholdingsIds = fundShareholdings.stream()
          .filter(shareholder -> shareholder.getFundShareholdingType().equals(FundShareholdingTypeEnum.DEBT))
          .map(fundShareholder -> fundShareholder.getInvestor().getSummary().getId()).collect(Collectors.toList());
    } else {
      investorShareholdingsIds = fundShareholdings.stream().map(fundShareholder -> fundShareholder.getInvestor().getSummary().getId())
          .collect(Collectors.toList());
    }
    if (!investorShareholdingsIds.isEmpty()) {
      List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findByFundShareholdersAndNameLikeAndTypeInAndActiveTrue(
          word, investorShareholdingsIds, types);
      result.addAll(africinvestEntityMapper.africinvestEntitySummaryListToAfricinvestEntityDtoList(entities));

      Collections.sort(result, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()) >= 0 ? 1 : -1);
    }
    return result;
  }

  public List<AfricinvestEntityDto> getEntitySummariesDebt(List<AfricinvestEntityEnumType> types) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<Long> investorShareholdingsIds = fundUtilsService.findAllShareholdings();
//      if (!investorShareholdingsIds.isEmpty()) {
    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findActiveEntitiesByFundShareholdingTypeAndTypes(
        FundShareholdingTypeEnum.DEBT, types);
    result.addAll(africinvestEntityMapper.africinvestEntitySummaryListToAfricinvestEntityDtoList(entities));

    Collections.sort(result, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()) >= 0 ? 1 : -1);
//      }
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getFoundInvestorsCompaniesContactsUsers(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR, AfricinvestEntityEnumType.COMPANY, AfricinvestEntityEnumType.CONTACT,
            AfricinvestEntityEnumType.USER));
    return getEntitySummariesByTypes(word, types);
  }


  @Override
  public List<Object> getEntitySummariesAndDeal(String searchTerm, List<AfricinvestEntityEnumType> types, boolean includeAccessRights) {
    List<Object> resultList = new ArrayList<>();

    List<Object> dealObjects = africinvestEntityDealService.getDealGlobalSearch(searchTerm, includeAccessRights);

    SpecificationConfig aesSpecificationConfig = new SpecificationConfig();
    Specification<AfricinvestEntitySummary> entitySpecification = Specification.where(
        new EntitySpecification<>(new AfricinvestEntitySummarySpecification(types, null, null, searchTerm, true), aesSpecificationConfig));
    if (includeAccessRights) {
      entitySpecification = entitySpecification.and(accessRightsEntityService.getAfricinvestEntitySummarySpecification(types));
    }
    List<AfricinvestEntitySummary> entitySummaries = africinvestEntitySummaryRepository.findAll(entitySpecification);
    entitySummaries.forEach(aeSummary -> resultList.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary)));

    dealObjects.stream().filter(deal -> deal instanceof Map).map(deal -> (Map<String, Object>) deal)
        .forEach(dealMap -> dealMap.put("type", "DEAL"));

    resultList.addAll(dealObjects);

    return resultList;
  }


  @Override
  public List<AfricinvestEntityDto> getFoundInvestorsCompaniesContactsTagsFunds(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR, AfricinvestEntityEnumType.COMPANY, AfricinvestEntityEnumType.CONTACT,
            AfricinvestEntityEnumType.TAG, AfricinvestEntityEnumType.FUND));
    return getEntitySummariesByTypes(word, types);
  }

  @Override
  public List<AfricinvestEntityDto> getFoundInvestorsVehiclesCompaniesContactsTagsFunds(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR, AfricinvestEntityEnumType.COMPANY, AfricinvestEntityEnumType.CONTACT,
            AfricinvestEntityEnumType.TAG, AfricinvestEntityEnumType.FUND));
    return getEntitySummariesByTypes(word, types);
  }

  @Override
  public List<AfricinvestEntityDto> getFoundInvestorsCompaniesOtherCompanies(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.COMPANY, AfricinvestEntityEnumType.INVESTOR));
    Specification spec = findByNameLikeAndTypeInAndActiveTrueSpecification(word, types);
    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findAll(spec);
    for (AfricinvestEntitySummary aeSummary : entities) {
      AfricinvestEntityDto africinvestEntityDto = africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary);
      if (aeSummary.getCategory() != null && (aeSummary.getCategory().equals(AfricinvestEntityCategoryEnum.OTHER) || aeSummary.getCategory()
          .equals(AfricinvestEntityCategoryEnum.DEAL))) {
        Optional<Company> company = companyRepository.findById(aeSummary.getId());
        company.ifPresent(c -> africinvestEntityDto.setParentGroup(
            c.getParentGroup() != null ? africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(c.getParentGroup()) : null));
      }
      result.add(africinvestEntityDto);
    }
    Collections.sort(result, (o1, o2) -> {
      if (o1.getName().compareToIgnoreCase(o2.getName()) >= 0) {
        return 1;
      }

      return -1;
    });
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getFoundInvestorsContacts(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR, AfricinvestEntityEnumType.CONTACT));
    return getEntitySummariesByTypes(word, types);
  }

  @Override
  public List<AfricinvestEntityDto> getFoundContacts(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.CONTACT));
    return getEntitySummariesByTypes(word, types);
  }

  @Override
  public List<AfricinvestEntityDto> getFoundCompaniesContacts(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.COMPANY, AfricinvestEntityEnumType.CONTACT));
    return getEntitySummariesByTypes(word, types);
  }

  @Override
  public List<AfricinvestEntityDto> getFoundContactsUsers(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.CONTACT, AfricinvestEntityEnumType.USER));
    return getEntitySummariesByTypes(word, types);
  }

  @Override
  public List<AfricinvestEntityDto> getFoundFunds(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.FUND));
    return getEntitySummariesByTypes(word, types);

  }

  @Override
  public List<AfricinvestEntityDto> getFundsWithEditPermissionOnInvestorSection(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.FUND));
    AccessRightsFundSpecification accessRightsFundSpecification = accessRightsSpecificationService.getAccessRightsFundSpecificationWithInvestorEditPermission();
    AccessRightsAfricinvestEntitySummarySpecification specification = new AccessRightsAfricinvestEntitySummarySpecification(
        types, null, null, null, accessRightsFundSpecification, null, null, null, null);
    List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findAll(specification);
    List<AfricinvestEntityDto> result = new ArrayList<>();
    for (AfricinvestEntitySummary aeSummary : summaries) {
      result.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary));
    }
    Collections.sort(result, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()) >= 0 ? 1 : -1);
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getFoundInvestorsFundsCompaniesContactsUsers(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR, AfricinvestEntityEnumType.FUND, AfricinvestEntityEnumType.COMPANY,
            AfricinvestEntityEnumType.CONTACT, AfricinvestEntityEnumType.USER));
    return getEntitySummariesByTypes(word, types);
  }

  @Override
  public List<AfricinvestEntityDto> getFoundInvestorsFundsCompaniesContactsUsersSPV(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR, AfricinvestEntityEnumType.FUND, AfricinvestEntityEnumType.COMPANY,
            AfricinvestEntityEnumType.CONTACT, AfricinvestEntityEnumType.USER, AfricinvestEntityEnumType.SPV,
            AfricinvestEntityEnumType.OTHER_SHAREHOLDER));
    return getEntitySummariesByTypes(word, types);
  }

  @Override
  public List<AfricinvestEntityDto> getFoundInvestorsCompaniesContactsFund(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR, AfricinvestEntityEnumType.COMPANY, AfricinvestEntityEnumType.CONTACT,
            AfricinvestEntityEnumType.FUND));
    return getEntitySummariesByTypes(word, types);
  }

  @Override
  public List<AfricinvestEntityDto> getFoundInvestors(String word) {
    return getEntitySummariesByTypes(word, Arrays.asList(AfricinvestEntityEnumType.INVESTOR));

  }

  @Override
  public List<AfricinvestEntityDto> getFoundInvestorsShareholdersPerFund(Long fundId, boolean isDebtFilterEnabled, String word) {
    return getEntitySummariesByFundAndTypes(fundId, isDebtFilterEnabled, word, Arrays.asList(AfricinvestEntityEnumType.INVESTOR));

  }

  @Override
  public List<AfricinvestEntityDto> getFoundInvestorsShareholdersDebt() {
    return getEntitySummariesDebt(Arrays.asList(AfricinvestEntityEnumType.INVESTOR));

  }

  @Override
  public List<AfricinvestEntityDto> getFoundCompanies(String word) {
    return getEntitySummariesByTypes(word, Arrays.asList(AfricinvestEntityEnumType.COMPANY));
  }

  @Override
  public List<AfricinvestEntityDto> getFoundSicarCompanies(String word) {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<AfricinvestEntityEnumType> types = new ArrayList<>();
    List<String> subType = new ArrayList<>();
    List<AfricinvestEntityCategoryEnum> category = new ArrayList<>();
    types.add(AfricinvestEntityEnumType.COMPANY);
    subType.add("SICAR");
    category.add(AfricinvestEntityCategoryEnum.OTHER);
    Specification<AfricinvestEntitySummary> entitySpecification = Specification.where(
        new EntitySpecification<>(new AfricinvestEntitySummarySpecification(types, category, subType, word, true), specificationConfig));
    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findAll(
        Specification.where(entitySpecification).and(accessRightsEntityService.getAfricinvestEntitySummarySpecification(types)));

    for (AfricinvestEntitySummary aeSummary : entities) {
      result.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary));
    }

    result.sort((o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()) >= 0 ? 1 : -1);
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getFoundCompaniesOtherCategoryDealCategory(String searchTerm) {
    List<AfricinvestEntityDto> result = new ArrayList<>();

    List<AfricinvestEntityEnumType> companyType = Collections.singletonList(AfricinvestEntityEnumType.COMPANY);
    List<AfricinvestEntityCategoryEnum> otherCategory = Collections.singletonList(AfricinvestEntityCategoryEnum.OTHER);
    List<AfricinvestEntityCategoryEnum> dealCategory = Collections.singletonList(AfricinvestEntityCategoryEnum.DEAL);

    Specification<AfricinvestEntitySummary> companyOtherSpec = Specification.where(
        new EntitySpecification<>(new AfricinvestEntitySummarySpecification(companyType, otherCategory, null, searchTerm, true),
            new SpecificationConfig())).and(accessRightsEntityService.getAfricinvestEntitySummarySpecification(companyType));

    Specification<AfricinvestEntitySummary> companyDealSpec = Specification.where(
        new EntitySpecification<>(new AfricinvestEntitySummarySpecification(companyType, dealCategory, null, searchTerm, true),
            new SpecificationConfig())).and(accessRightsEntityService.getAfricinvestEntitySummarySpecification(companyType));

    Specification<AfricinvestEntitySummary> combinedSpec = companyOtherSpec.or(companyDealSpec);

    // Fetch entities based on the combined specification
    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findAll(combinedSpec);

    for (AfricinvestEntitySummary aeSummary : entities) {
      if (!(aeSummary.getCategory().equals(AfricinvestEntityCategoryEnum.OTHER) && aeSummary.getSubType() != null && aeSummary.getSubType()
          .equals("SICAR"))) {
        result.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary));
      }

    }
    Collections.sort(result, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()) >= 0 ? 1 : -1);
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getFoundCompaniesByDealCategory(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<AfricinvestEntityCategoryEnum> categories = new ArrayList<>(Arrays.asList(AfricinvestEntityCategoryEnum.DEAL));
    List<AfricinvestEntityEnumType> types = new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.COMPANY));

    Specification<AfricinvestEntitySummary> spec = Specification.where(
        new EntitySpecification<>(new AfricinvestEntitySummarySpecification(types, categories, null, word, true),
            new SpecificationConfig()));

    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findAll(
        spec.and(accessRightsEntityService.getAfricinvestEntitySummarySpecification(types)));
    for (AfricinvestEntitySummary aeSummary : entities) {
      result.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary));
    }
    Collections.sort(result, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()) >= 0 ? 1 : -1);
    return result;
  }


  @Override
  public List<AfricinvestEntityDto> getFoundUsers(String word) {
    return getEntitySummariesByTypes(word, Arrays.asList(AfricinvestEntityEnumType.USER));

  }

  @Override
  public List<AIUserDto> getFoundUserName(String word) throws InterruptedException {
    List<AIUserDto> result = new ArrayList<>();

    AfricinvestEntitySearshThread userThread = new AfricinvestEntitySearshThread(word, AfricinvestEntityEnumType.USER_NAME,
        africinvestEntitySearsh);
    Thread user = new Thread(userThread);
    user.start();
    user.join();

    result.addAll(userThread.getUsers());

    Collections.sort(result, (o1, o2) -> {
      if (o1.getFirstName().compareToIgnoreCase(o2.getFirstName()) >= 0) {
        return 1;
      }

      return -1;
    });
    return result;
  }

  @Override
  public List<InvestorDto> getInvestorName(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.INVESTOR));
    List<AfricinvestEntityDto> entities = getEntitySummariesByTypes(word, types);
    return investorRepository.findAllInvestorByIds(entities.stream().map(AfricinvestEntityDto::getId).toList());
  }

  @Override
  public List<AfricinvestEntityDto> getFoundOtherCompaniesContacts(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    //other companies
    List<AfricinvestEntityCategoryEnum> categories = new ArrayList<>(Arrays.asList(AfricinvestEntityCategoryEnum.OTHER));
    List<AfricinvestEntityEnumType> types = new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.COMPANY));

    Specification<AfricinvestEntitySummary> companyOtherSpecification = findByNameLikeAndTypeInAndCategoryInAndActiveTrueSpecification(word,
        categories, types);
    Specification<AfricinvestEntitySummary> contactSpecification = findByNameLikeAndTypeInAndActiveTrueSpecification(word,
        Arrays.asList(AfricinvestEntityEnumType.CONTACT));

    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findAll(
        companyOtherSpecification.or(contactSpecification));

    for (AfricinvestEntitySummary aeSummary : entities) {
      result.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary));
    }
    Collections.sort(result, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()) >= 0 ? 1 : -1);
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getCompaniesCategoryInvestorAndContacts(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<AfricinvestEntityCategoryEnum> categories = new ArrayList<>(Arrays.asList(AfricinvestEntityCategoryEnum.INVESTOR));
    Specification<AfricinvestEntitySummary> companyCategoryInvestorSpecification = findByNameLikeAndTypeInAndCategoryInAndActiveTrueSpecification(
        word, categories, Arrays.asList(AfricinvestEntityEnumType.COMPANY));

    Specification<AfricinvestEntitySummary> contactSpecification = findByNameLikeAndTypeInAndActiveTrueSpecification(word,
        Arrays.asList(AfricinvestEntityEnumType.CONTACT));

    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findAll(
        companyCategoryInvestorSpecification.or(contactSpecification));

    for (AfricinvestEntitySummary aeSummary : entities) {
      result.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary));
    }
    Collections.sort(result, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()) >= 0 ? 1 : -1);
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getFoundParentInvestor() {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.INVESTOR));
    List<String> subTypes = new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.VEHICLE.toString()));

    List<AfricinvestEntityDto> entities = getEntitySummariesByTypesAndSubtype("", types, subTypes, Boolean.FALSE, true);
    Collections.sort(entities, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()) >= 0 ? 1 : -1);
    return entities;
  }

  @Override
  public List<InvestorDto> getFoundParentInvestor(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.INVESTOR));
    List<String> subTypes = new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.VEHICLE.toString()));
    List<AfricinvestEntityDto> entities = getEntitySummariesByTypesAndSubtype(word, types, subTypes, Boolean.FALSE, true);
    return investorRepository.findAllInvestorByIds(entities.stream().map(AfricinvestEntityDto::getId).toList());
  }


  @Override
  public List<AfricinvestEntityDto> getInvestorsFundsContactsCompanies(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR, AfricinvestEntityEnumType.FUND, AfricinvestEntityEnumType.CONTACT,
            AfricinvestEntityEnumType.COMPANY));
    return getEntitySummariesByTypes(word, types);

  }

  @Override
  public List<AfricinvestEntityDto> getRelatedToAlertEntities(String searchTerm) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR, AfricinvestEntityEnumType.FUND, AfricinvestEntityEnumType.CONTACT,
            AfricinvestEntityEnumType.COMPANY));

    List<AfricinvestEntityDto> result = new ArrayList<>();

    SpecificationConfig specificationConfig = new SpecificationConfig();

    Specification<AfricinvestEntitySummary> entitySpecification = Specification.where(
        new EntitySpecification<>(new AfricinvestEntitySummarySpecification(types, null, null, searchTerm, true), specificationConfig));

    AccessRightsAfricinvestEntitySummaryAlertRelatedSpecification accessRightsSpecification = accessRightsEntityService.getAfricinvestEntitySummaryAlertedRelatedSpecification();

    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findAll(
        Specification.where(entitySpecification).and(accessRightsSpecification));

    for (AfricinvestEntitySummary aeSummary : entities) {
      result.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary));
    }
    Collections.sort(result, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()) >= 0 ? 1 : -1);
    return result;

  }

  @Override
  public List<AfricinvestEntityDto> getFoundInvestorsContactsUsersOtherCompanies(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR, AfricinvestEntityEnumType.CONTACT, AfricinvestEntityEnumType.USER));
    result.addAll(getEntitySummariesByTypes(word, types));
    //other companies
    result.addAll(getOtherCompanies(word));
    Collections.sort(result, (o1, o2) -> {
      if (o1.getName().compareToIgnoreCase(o2.getName()) >= 0) {
        return 1;
      }

      return -1;
    });
    return result;
  }

  @Override
  public void deleteAfricinvestEntity(AfricinvestEntity africinvestEntity) {
    conflictedOutlookContactRepository.deleteByAfricaInvestEntity(africinvestEntity.getId());
    africinvestEntityRepository.deleteById(africinvestEntity.getId());
    if (africinvestEntity.getSummary() != null) {
      africinvestEntitySummaryRepository.deleteById(africinvestEntity.getSummary().getId());
    }
  }


  public List<AfricinvestEntityDto> getOtherCompanies(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    Specification<AfricinvestEntitySummary> spec = findByNameLikeAndTypeInAndCategoryInAndActiveTrueSpecification(word,
        Arrays.asList(AfricinvestEntityCategoryEnum.OTHER), Arrays.asList(AfricinvestEntityEnumType.COMPANY));
    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findAll(spec);
    for (AfricinvestEntitySummary aeSummary : entities) {
      result.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary));
    }
    Collections.sort(result, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()) >= 0 ? 1 : -1);
    return result;
  }

  @Override
  public List<MessageReceiverDto> getMessageReceivers(String word) {
    List<MessageReceiverDto> result = new ArrayList<>();
    List<AfricinvestEntityEnumType> aeTypes = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.USER, AfricinvestEntityEnumType.FUND));
    Specification spec = findByNameLikeAndTypeInAndActiveTrueSpecification(word, aeTypes);
    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findAll(spec);

    List<Office> offices = officeRepository.findByOfficeNameLikeAndActiveTrue(word);
    for (AfricinvestEntitySummary aeSummary : entities) {
      result.addAll(chatMapper.africinvestEntitySummaryToMessageReceiverDtoList(aeSummary));
    }
    for (Office office : offices) {
      result.add(chatMapper.officeToMessageReceiverDto(office));
    }

    return result;
  }

  @Override
  public List<AlertAssigneeDto> getUsersFundsTeamDealsTeam(String word) {
    List<AlertAssigneeDto> result = new ArrayList<>();
    List<AfricinvestEntityEnumType> aeTypes = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.USER, AfricinvestEntityEnumType.FUND, AfricinvestEntityEnumType.COMPANY));
    Specification spec = findByNameLikeAndTypeInAndActiveTrueSpecification(word, aeTypes);
    List<AfricinvestEntitySummary> africinvestEntitySummaries = africinvestEntitySummaryRepository.findAll(spec);

    africinvestEntitySummaries.stream().filter(aes -> aes.getType().equals(AfricinvestEntityEnumType.USER))
        .map(africinvestEntityMapper::africinvestEntitySummaryToAfricinvestEntityDto)
        .forEach(assignee -> result.add(new AlertAssigneeDto(assignee, assignee.getName(), AssigneeTypeEnum.USER)));

    africinvestEntitySummaries.stream().filter(aes -> aes.getType().equals(AfricinvestEntityEnumType.FUND))
        .map(africinvestEntityMapper::africinvestEntitySummaryToAfricinvestEntityDto)
        .forEach(assignee -> result.add(new AlertAssigneeDto(assignee, assignee.getName() + "(Fund Team)", AssigneeTypeEnum.FUND_TEAM)));

    africinvestEntitySummaries.stream().filter(aes -> aes.getType().equals(AfricinvestEntityEnumType.COMPANY))
        .map(aes -> dealRepository.findByCompanyId(aes.getAfricinvestEntity().getId())).flatMap(List::stream).forEach(deal -> result.add(
            new AlertAssigneeDto(dealOverviewMapper.dealToDealNameDto(deal), deal.getDealName() + "(Deal Team)", AssigneeTypeEnum.DEAL_TEAM)));

    return result;
  }

  public List<AfricinvestEntityDto> getFundsInvestorsContactsUsersOtherCompanies(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.FUND, AfricinvestEntityEnumType.INVESTOR, AfricinvestEntityEnumType.CONTACT,
            AfricinvestEntityEnumType.USER));
    result.addAll(getEntitySummariesByTypes(word, types));
    result.addAll(getOtherCompanies(word));
    Collections.sort(result, (o1, o2) -> {
      if (o1.getName().compareToIgnoreCase(o2.getName()) >= 0) {
        return 1;
      }

      return -1;
    });
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getAfricInvestEntityByType(AfricinvestEntityEnumType type, String... word) {
    List<AfricinvestEntitySummary> ae_summary;
    List<AfricinvestEntityDto> dto = new ArrayList<>();
    if (Arrays.stream(word).count() > 0) {
      List<AfricinvestEntityDto> result = new ArrayList<>();
      List<AfricinvestEntityEnumType> types = new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.TAG));
      result.addAll(getEntitySummariesByTypes(Arrays.stream(word).findFirst().get(), types));
      return result;
    } else {
      ae_summary = africinvestEntitySummaryRepository.findByType(type);
      for (AfricinvestEntitySummary ae : ae_summary) {
        dto.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(ae));
      }
      return dto;
    }
  }

  @Override
  public List<AfricinvestEntityDto> getMeetingParticipants() {
    Set<Long> participantsIds = contactRepository.findAllContactIdsMainMailNotNull();
    List<AfricinvestEntitySummary> entitySummaries = (List<AfricinvestEntitySummary>) africinvestEntitySummaryRepository.findAllById(
        new ArrayList<>(participantsIds));
    List<AfricinvestEntityDto> participants = africinvestEntityMapper.africinvestEntitySummaryListToAfricinvestEntityDtoList(
        entitySummaries);
    List<AIUser> users = aiuserRepository.findUsers();
    participants.addAll(users.stream().map(africinvestEntityMapper::africinvestEntityToAfricinvestEntityDto).toList());
    return participants;
  }

  @Override
  public List<AfricinvestEntityDto> getEntitiesByTypesAndName(String word, List<AfricinvestEntityEnumType> types) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findByNameLikeAndTypeInOrCategoryInAndActiveTrue(word,
        types);

    for (AfricinvestEntitySummary aeSummary : entities) {
      result.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary));
    }
    result.sort((o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()));
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getEntitiesByIds(List<Long> ids) {
    List<AfricinvestEntitySummary> foundEntities = new ArrayList<>();
    africinvestEntitySummaryRepository.findAllById(ids).forEach(foundEntities::add);
    return foundEntities.stream().map(africinvestEntityMapper::africinvestEntitySummaryToAfricinvestEntityDto).toList();
  }

  @Override
  public List<Object> getFoundDeals(String word) throws InterruptedException {

    List<Object> resultList = new ArrayList<>();
    List<Object> dealObjects = africinvestEntityDealService.getDealGlobalSearch(word, true);

    dealObjects.stream().filter(deal -> deal instanceof Map).map(deal -> (Map<String, Object>) deal)
        .forEach(dealMap -> dealMap.put("type", "DEAL"));

    resultList.addAll(dealObjects);

    return resultList;
  }

  @Override
  public List<Object> getDealsRelatedToFund(String word, Long fundId) throws InterruptedException {
    List<Object> resultList = new ArrayList<>();
    List<Object> dealObjects = africinvestEntityDealService.getDealGlobalSearch(word, true);

    dealObjects.stream().filter(deal -> deal instanceof Map).map(deal -> (Map<String, Object>) deal)
        .forEach(dealMap -> dealMap.put("type", "DEAL"));

    resultList.addAll(dealObjects);

    List<Long> relatedToFundDeals = dealRepository.findByFundInChargeId(fundId);

    resultList = resultList.stream()
        .filter(obj -> {
          if (obj instanceof DealNameDto dto) {
            Long id = dto.getId();
            return relatedToFundDeals.contains(id);
          }
          return false;
        })
        .collect(Collectors.toList());

    return resultList;
  }

  @Override
  public List<AfricinvestEntityDto> getFundsRelatedToDealCompanies(String word, Long companyId) {
    List<AfricinvestEntityDto> resultList = new ArrayList<>();
    List<AfricinvestEntityEnumType> types = new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.FUND));
    List<AfricinvestEntityDto> dtos = getEntitySummariesByTypes(word, types);
    List<Long> fundRelatedToCompanyIds = dealRepository.findAllDealFirstInvestmentIdsByCompanyId(companyId);
    dtos.stream()
        .forEach(obj -> {
          Long id = obj.getId();
          if (fundRelatedToCompanyIds.contains(id)) {
            resultList.add(obj);
          }
        });

    return resultList;
  }


  Specification<AfricinvestEntitySummary> findByNameLikeAndTypeInAndActiveTrueSpecification(String word,
      List<AfricinvestEntityEnumType> types) {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<AfricinvestEntitySummary> entitySpecification = Specification.where(
        new EntitySpecification<>(new AfricinvestEntitySummarySpecification(types, null, null, word, true), specificationConfig));

    return Specification.where(entitySpecification).and(accessRightsEntityService.getAfricinvestEntitySummarySpecification(types));

  }

  Specification<AfricinvestEntitySummary> findByNameLikeAndTypeInAndCategoryInAndActiveTrueSpecification(String word,
      List<AfricinvestEntityCategoryEnum> categories, List<AfricinvestEntityEnumType> types) {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<AfricinvestEntitySummary> entitySpecification = Specification.where(
        new EntitySpecification<>(new AfricinvestEntitySummarySpecification(types, categories, null, word, true), specificationConfig));

    return Specification.where(entitySpecification).and(accessRightsEntityService.getAfricinvestEntitySummarySpecification(types));

  }
}
