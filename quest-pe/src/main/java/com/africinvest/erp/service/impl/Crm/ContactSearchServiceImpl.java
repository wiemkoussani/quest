package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.agentic.model.contact.*;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ContactInfoMapper;
import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.crm.OtherCompany;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.shared.TableColumn;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.*;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.shared.dynamicTable.TableVisibilityDetailsDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ComponentIdentifierForVisibilityEnum;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.service.Crm.*;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.impl.shared.dynamicTable.ITableVisibilityService;
import com.africinvest.erp.views.ContactView;
import com.africinvest.utils.ProjectionService;
import com.africinvest.utils.SpecificationUtilsService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.blazebit.persistence.CriteriaBuilder;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@AllArgsConstructor
public class ContactSearchServiceImpl implements IContactSearchService {


  public static final int UNLIMITED_SIZE = 2147483647;
  private final IContactSpecificationProvider contactSpecificatioProvider;
  private final ContactRepository contactRepository;
  private final ParameterMapper parameterMapper;
  private final SessionBean sessionBean;
  private final AIUserRepository userRepository;
  private final ContactMapper contactMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final ContactInfoMapper contactInfoMapper;
  private final IComplianceRuleService ruleService;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final EntityViewManager entityViewManager;
  private final CriteriaBuilderFactory criteriaBuilderFactory;
  private final ProjectionService projectionService;
  private final SpecificationUtilsService specificationUtilsService;
  private final IContactService contactService;
  private final ITableVisibilityService tableVisibilityService;
    @PersistenceContext
  private EntityManager entityManager;

    @Override
  public List<Long> getAllContactIds() {
    return contactRepository.findAllContactIds();
  }

  @Override
  public List<Long> getAllContactIdsByFilter(ContactFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(0, UNLIMITED_SIZE);
    SpecificationConfig specificationConfig = new SpecificationConfig();
    ResultListWrapper<Contact> resultListWrapper =
        getContactFromSpecification(filter, pageRequest, specificationConfig);
    Collection<Contact> contactGridDtos = resultListWrapper.getResults();
    return contactGridDtos.stream().map(Contact::getId).toList();
  }

  public List<ContactView> getContactViews(Specification specification, PageRequest page) {
    List<Long> ids = projectionService.getContactIds(specification, page);

    CriteriaBuilder<Contact> cb = criteriaBuilderFactory.create(entityManager, Contact.class);

    CriteriaBuilder<ContactView> viewCriteriaBuilder = entityViewManager.applySetting(
        EntityViewSetting.create(ContactView.class), cb);

    cb.where("id").in(ids);

    Set<ContactView> contactViews = new HashSet<>(viewCriteriaBuilder.getResultList());
    Map<Long, ContactView> contactViewMap = contactViews.stream()
        .collect(Collectors.toMap(ContactView::getId, contactView -> contactView));

    List<ContactView> sortedContactViews = ids.stream()
        .map(contactViewMap::get)
        .collect(Collectors.toList());

    return sortedContactViews;
  }

  @Override
  public List<ContactInfoDto> getMainInfos(Long id) {
    System.err.println(id);
    Contact contact = contactRepository.findById(id).get();
    List<ContactInfo> contactInfos = contact.getInfo();
    List<ContactInfoDto> dtos = new ArrayList<>();
    for (ContactInfo info : contactInfos) {
      if ((info.getInfoType() == ContactInfoEnum.EMAIL && info.isMain())
          || (info.getInfoType() == ContactInfoEnum.PHONE && info.isMain())) {
        System.err.println(info.getInfoType());
        System.err.println(info.getType());
        System.err.println(info.getValue());
        dtos.add(contactInfoMapper.contactInfoToContactInfoDto(info));
      }
    }
    return dtos;
  }

  @Transactional
  @Override
  public ResultListWrapper<ContactGridDto> getInvestorContacts(
      Long investorId, int pageNumber, int itemPerPage) {
    Page<Contact> contacts =
        contactRepository.findAllInvestorContacts(
            investorId, PageRequest.of(pageNumber - 1, itemPerPage));
    List<ContactGridDto> result = new ArrayList<>();
    for (Contact contact : contacts) {
      ContactGridDto dto = contactMapper.contactToContactGridDto(contact);
      if (contact.getEmployee() instanceof Investor) {
        dto.setType("Investor");
      } else if (contact.getEmployee() instanceof Company) {
        Company company = (Company) contact.getEmployee();
        if (company.getDynamicCompanyStatus() != null) {
          dto.setType(company.getDynamicCompanyStatus().name());
        }
      } else if (contact.getEmployee() instanceof OtherCompany) {
        OtherCompany company = (OtherCompany) contact.getEmployee();
        if (company.getType() != null) {
          dto.setType(company.getType().getValue());
        }
      }
      result.add(dto);
    }
    Long count = contactRepository.countAllInvestorContacts(investorId);
    return new ResultListWrapper<>(count, result);
  }

  @Override
  public Map<Long, List<ContactNameDto>> getContactsEmployedByInvestors(
      List<AfricinvestEntityDto> investorContactList) {
    Map<Long, List<ContactNameDto>> result = new HashMap<>();
    List<Long> investorIds = new ArrayList<>();
    List<Long> contactIds = new ArrayList<>();
    for (AfricinvestEntityDto dto : investorContactList) {
      if (dto.getType() == AfricinvestEntityEnumType.INVESTOR) {
        investorIds.add(dto.getId());
      } else {
        contactIds.add(dto.getId());
      }
    }
    List<AfricinvestEntityEnumType> types =
        new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.INVESTOR));
    ArrayList<Contact> contactsRelatedToInvestor =
        (ArrayList<Contact>)
            contactRepository.findAllByIdInAndEmployerShortcutTypeIn(contactIds, types);
    for (Contact contact : contactsRelatedToInvestor) {
      if (contact.getEmployerShortcut() != null
          && !investorIds.contains(contact.getEmployerShortcut().getId())) {
        investorIds.add(contact.getEmployerShortcut().getId());
        investorContactList.add(
            africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(
                contact.getEmployerShortcut()));
      }
    }
    ArrayList<Contact> contacts =
        (ArrayList<Contact>) contactRepository.findByEmployerShortcutIdIn(investorIds);
    for (AfricinvestEntityDto afr : investorContactList) {
      if (afr.getType() == AfricinvestEntityEnumType.INVESTOR) {
        result.put(afr.getId(), new ArrayList<>());
        for (Contact contact : contacts) {
          if (contact.getEmployerShortcut().getId().equals(afr.getId())) {
            result.get(afr.getId()).add(contactMapper.contactToContactNameDto(contact));
          }
        }
      }
    }
    return result;
  }

  @Override
  public Map<Long, List<ContactNameDto>> getAllContactsEmployedByInvestors() {
    Map<Long, List<ContactNameDto>> result = new HashMap<>();
    List<AfricinvestEntityEnumType> types =
        new ArrayList<>(Arrays.asList(AfricinvestEntityEnumType.INVESTOR));
    ArrayList<Contact> contactsRelatedToInvestor =
        (ArrayList<Contact>) contactRepository.findAllByEmployerShortcutTypeIn(types);
    for (Contact contact : contactsRelatedToInvestor) {
      if (contact.getEmployerShortcut() != null) {
        if (result.keySet().contains(contact.getEmployerShortcut().getId())) {
          result
              .get(contact.getEmployerShortcut().getId())
              .add(contactMapper.contactToContactNameDto(contact));
        } else {
          result.put(
              contact.getEmployerShortcut().getId(),
              new ArrayList<>(Arrays.asList(contactMapper.contactToContactNameDto(contact))));
        }
      }
    }
    return result;
  }

  @Override
  public List<ContactNameDto> getContactsById(List<Long> ids) {
    List<ContactNameDto> results = new ArrayList<>();
    if (ids.size() != 0) {
      List<Contact> contacts;
      contacts = contactRepository.findAllByIdIn(ids);
      for (Contact contact : contacts) {
        results.add(contactMapper.contactToContactNameDto(contact));
      }
    }
    return results;
  }


  @Override
  public List<ContactNameDto> getContactDtosByWord(String word) {
    List<Contact> contacts = getContactByWord(word);
    List<ContactNameDto> contactsDto = new ArrayList<>();
    for (Contact contact : contacts) {
      contactsDto.add(contactMapper.contactToContactNameDto(contact));
    }
    return contactsDto;
  }

  @Override
  public List<Contact> getContactByWord(String word) {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    specificationConfig.setSearchTerm(word);
    ContactFilterDto filter = new ContactFilterDto();
    filter.setFirstName("");
    Specification<Contact> specification = contactSpecificatioProvider.getContactFromSpecification(filter, specificationConfig);
    specification = specification.and(accessRightsSpecificationService.getContactSpecification(PrivilegeLevelsConstants.LIST_ACCESS));
    List<Contact> contacts = contactRepository.findAll(specification);
    return contacts;
  }

  @Transactional
  public ResultListWrapper<Contact> getContactFromSpecification(
      ContactFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig,
      AIUser... user) {
    Specification<Contact> specification =
        this.contactSpecificatioProvider.getContactFromSpecification(
            filter, specificationConfig, user);
    specification = specification.and(accessRightsSpecificationService.getContactSpecification(PrivilegeLevelsConstants.LIST_ACCESS));
    List<Contact> contacts = contactRepository.findAll(specification, page).getContent();
    Long count = contactRepository.count(specification);
    return new ResultListWrapper<>(count, contacts);
  }


  @Override
  public ResultListWrapper<ContactGridDto> getContactPageOutlook(
      ContactFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig,
      AIUser... user) {
    ResultListWrapper<Contact> result;
    if (sessionBean.getUser() != null) {
      result = getContactFromSpecification(filter, page, specificationConfig);
    } else {
      result = getContactFromSpecification(filter, page, specificationConfig, user);
    }
    List<Contact> contacts = (List) result.getResults();
    System.err.println(contacts.size());
    List<ContactGridDto> contactsDto = new ArrayList<>();
    AIUser currentUser;
    if (sessionBean.getUser() != null) {
      currentUser = userRepository.findById(sessionBean.getUserId()).orElse(null);
    } else {
      currentUser = Arrays.stream(user).filter(s -> s != null).findFirst().get();
    }
    for (Contact contact : contacts) {
      ContactGridDto dto = contactMapper.contactToContactGridDto(contact);
      if (contact.getInfo() != null) {
        for (ContactInfo info : contact.getInfo()) {
          if (info.isMain() && ContactInfoEnum.EMAIL.equals(info.getInfoType())) {
            if (!info.isExclusive() || contactService.isVisibleForLoggedUser(ContactInfoEnum.EMAIL, currentUser)) {
              dto.setEmail(info.getValue());
            }
          }
          if (info.isMain() && ContactInfoEnum.PHONE.equals(info.getInfoType())) {
            if (!info.isExclusive() || contactService.isVisibleForLoggedUser(ContactInfoEnum.PHONE, currentUser)) {
              dto.setPhone(info.getValue());
            }
          }
        }
      }
      dto.setFollowed(currentUser.getFollowedContacts().contains(contact));
      contactsDto.add(dto);
    }
    System.err.println(result.getCount());
    return new ResultListWrapper<>(result.getCount(), contactsDto);
  }

  @Override
  public ResultListWrapper<ContactGridDto> getContactPageAtSpecificRevision(
      ContactFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig,
      Integer revisionId) {
    List<Contact> contacts =
        getContactPageFromRepository(filter, page, specificationConfig, revisionId);
    List<ContactGridDto> contactsDto = new ArrayList<>();
    AIUser currentUser = userRepository.findById(sessionBean.getUserId()).orElse(null);
    for (Contact contact : contacts) {
      ContactGridDto dto = contactMapper.contactToContactGridDto(contact);
      if (contact.getInfo() != null) {
        if (contact.isExclusiveMail() && !contactService.isVisibleForLoggedUser(ContactInfoEnum.EMAIL)) {
          dto.setEmail(null);
        }
        if (contact.isExclusivePhone() && !contactService.isVisibleForLoggedUser(ContactInfoEnum.PHONE)) {
          dto.setPhone(null);
        }
      }
      dto.setFollowed(currentUser.getFollowedContacts().contains(contact));
      contactsDto.add(dto);
    }
    Long count = countContacts(filter, page, specificationConfig, revisionId);
    return new ResultListWrapper<>(count, contactsDto);
  }

  @Override
  public ResultListWrapper<ContactViewDto> getContactPage(
      int page,
      int itemPerPage,
      String sortField,
      String order,
      String groupByField,
      String searchTerm,
      ContactFilterDto filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);

      if (filter.getRuleId() == -1) {
      SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order, groupByField, searchTerm);
      return  getContactPageFromRepositoryNoRevision(filter, pageRequest, specificationConfig);
    } else {
      return ruleService.applyRulePageByIdWithConvertion(filter.getRuleId(), pageRequest, filter.isApplyAccessRights());
    }

  }

  /**
   * Returns all contacts (up to a maximum of 10) matching the given filter.
   * Handles both rule-based and standard filtering.
   *
   * @param filter the filter object containing search criteria and optional rule ID
   * @param searchTerm the searchTerm key
   * @return list of ContactViewDto (max 10)
   */
  public List<ContactViewDto> getTopTenContactsByFilter(ContactFilterDto filter, String searchTerm) {

    // Create a PageRequest with page 0 and size 10
    PageRequest pageRequest = PageRequest.of(0, 10);


    filter.setRuleId(-1L);
    // Standard filter: no rule applied
     SpecificationConfig specificationConfig = new SpecificationConfig(
             "id",
              "DESC",
              "",
              searchTerm
     );
    // Get paged result from repository
    ResultListWrapper<ContactViewDto> pageResult = getContactPageFromRepositoryNoRevision(
            filter, pageRequest, specificationConfig
    );
     // Return the content (list of contacts)
     return pageResult.getResults().stream().toList();
  }

  List<Contact> getContactPageFromRepository(
      ContactFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig,
      Integer revisionId) {
    if (revisionId == null) {
      return (List) getContactFromSpecification(filter, page, specificationConfig).getResults();
    } else {
      if (!filter.getRelatedCompanyInvestor().isEmpty()) {
        return contactRepository.findEntityContactsAtSpecificRevision(
            filter.getRelatedCompanyInvestor().get(0).getId(), revisionId);
      } else if (!filter.getEmployedBy().isEmpty() && !filter.getMainContactsByCompanies().isEmpty()) {
        return contactRepository.findEntityKeyContactsAtSpecificRevision(
            filter.getEmployedBy().get(0).getId(), filter.getMainContactsByCompanies().get(0), revisionId);
      } else if (!filter.getEmployedBy().isEmpty()) {
        return contactRepository.findEntityContactsAtSpecificRevision(
            filter.getEmployedBy().get(0).getId(), revisionId);
      }
      return new ArrayList<>();
    }
  }

  public ResultListWrapper<ContactViewDto> getContactPageFromRepositoryNoRevision(
      ContactFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig
  ) {
    Specification<Contact> specification =
        this.contactSpecificatioProvider.getContactFromSpecification(
            filter, specificationConfig, sessionBean.getUser());
    specification = specification.and(accessRightsSpecificationService.getContactSpecification(PrivilegeLevelsConstants.LIST_ACCESS));
    List<ContactView> contacts = getContactViews(specification, page);
    long count = contactRepository.count(specification);
    List<ContactViewDto> contactsDto = new ArrayList<>();
    boolean isEmailVisibleForLoggedUser = contactService.isVisibleForLoggedUser(ContactInfoEnum.EMAIL);
    boolean isPhoneVisibleForLoggedUser = contactService.isVisibleForLoggedUser(ContactInfoEnum.PHONE);

    for (ContactView contact : contacts) {
      ContactViewDto dto = contactMapper.contactViewToContactViewDto(contact);
      if (contact.getInfo() != null) {
        if (contact.isExclusiveMail() && !isEmailVisibleForLoggedUser) {
          dto.setEmail(null);
        }
        if (contact.isExclusivePhone() && !isPhoneVisibleForLoggedUser) {
          dto.setPhone(null);
        }
      }
      dto.setFollowed(sessionBean.getUser().getFollowedContacts().contains(contact));
      contactsDto.add(dto);
    }
    return new ResultListWrapper<>(count, contactsDto);
  }

  Long countContacts(
      ContactFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig,
      Integer revisionId) {
    if (revisionId == null) {
      return getContactFromSpecification(filter, page, specificationConfig).getCount();
    } else {
      if (filter.getRelatedCompanyInvestor() != null && !filter.getRelatedCompanyInvestor().isEmpty()) {
        return contactRepository.countContactsAtSpecificRevision(
            filter.getRelatedCompanyInvestor().get(0).getId(), revisionId);
      } else if (!filter.getEmployedBy().isEmpty() && !filter.getMainContactsByCompanies().isEmpty()) {
        return contactRepository.countKeyContactsAtSpecificRevision(
            filter.getEmployedBy().get(0).getId(), filter.getMainContactsByCompanies().get(0), revisionId);
      } else if (filter.getEmployedBy() != null && !filter.getEmployedBy().isEmpty()) {
        return contactRepository.countContactsAtSpecificRevision(
            filter.getEmployedBy().get(0).getId(), revisionId);
      }
      return 0L;
    }
  }

  @Transactional
  @Override
  public ResultListWrapper<ContactGridDto> getFilteredContacts(
      ContactFilterDto filter, int pageNumber, int itemsPerPage) {
    List<Parameter> typeFilter = new ArrayList<>();
    List<AfricinvestEntity> employedByFilter = new ArrayList<>();
    List<Long> relatedToFilter = new ArrayList<>();
    List<Long> locationFilter = new ArrayList<>();
    List<Location> locationDataBase = new ArrayList<>();
    for (ParameterDto param : filter.getTypes()) {
      typeFilter.add(parameterMapper.parameterDtoToParameter(param));
    }
    for (AfricinvestEntityDto param : filter.getEmployedBy()) {
      employedByFilter.add(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(param));
    }
    for (AfricinvestEntityDto param : filter.getRelatedTo()) {
      relatedToFilter.add(param.getId());
    }
    for (LocationDto location : filter.getLocations()) {
      locationFilter.add(location.getId());
    }
    locationFilter = specificationUtilsService.getLocationFilter(locationFilter);
    ResultListWrapper<Contact> contacts =
        contactRepository.findContactCustom(
            filter.getFirstName().toUpperCase(),
            filter.getLastName(),
            typeFilter,
            employedByFilter,
            relatedToFilter,
            locationFilter,
            PageRequest.of(pageNumber - 1, itemsPerPage),
            true);

    List<ContactGridDto> contactsDto = new ArrayList<>();
    for (Contact contact : contacts.getResults()) {
      if (contact.getEmployee() != null && contact.getMainMail() != null) {
        contactsDto.add(contactMapper.contactToContactGridDto(contact));
      }
    }
    return new ResultListWrapper<>(contacts.getCount(), contactsDto);
  }

  public ContactVisibleColumnsDTO getContactList(Collection<ContactViewDto> contacts) {
    TableVisibilityDetailsDto tableVisibility = tableVisibilityService
            .getTableColumnVisibility(ComponentIdentifierForVisibilityEnum.CONTACT)
            .getBody();
    List<String> visibleColumns = tableVisibility.getTableColumns().stream()
            .filter(tc -> !tc.isInvisible())
            .map(TableColumn::getTemplate)
            .collect(Collectors.toList());

    List<Map<String, Object>> projectedRows = contacts.stream()
            .map(contact -> projectVisibleColumns(contact, visibleColumns))
            .collect(Collectors.toList());
    return new ContactVisibleColumnsDTO(visibleColumns, projectedRows);
  }

  private Map<String, Object> projectVisibleColumns(ContactViewDto contact, List<String> columns) {
    Map<String, Object> row = new HashMap<>();
    for (String col : columns) {
      try {
        Object value = getFieldValue(contact, col);
        row.put(col, value);
      } catch (Exception e) {
        row.put(col, null);
      }
    }
    return row;
  }

  private Object getFieldValue(Object obj, String fieldName) throws Exception {
    // Support nested fields like "company.name"
    String[] parts = fieldName.split("\\.");
    Object value = obj;
    for (String part : parts) {
      Field field = value.getClass().getDeclaredField(part);
      field.setAccessible(true);
      value = field.get(value);
      if (value == null) break;
    }
    return value;
  }

  @Override
  public List<Contact> getContacts(ContactAgentFilterDTO filter, String searchTerm) {
    if(searchTerm == null){
      searchTerm = "";
    }
    SpecificationConfig specificationConfig = new SpecificationConfig(
            "id",
            "DESC",
            "",
            searchTerm
    );
    if (filter == null) {
      filter = new ContactAgentFilterDTO();
    }

    Specification<Contact> specification = contactSpecificatioProvider.getContactSpecificationFromFilter(filter, specificationConfig);
    specification = specification.and(accessRightsSpecificationService.getContactSpecification(PrivilegeLevelsConstants.LIST_ACCESS));
    List<Contact> contacts = contactRepository.findAll(specification);
    return contacts;
  }

  @Override
  public List<ContactModelDTO> getContactForLLM(ContactAgentFilterDTO filter, String searchTerm) {

    List<Contact> contacts = getContacts(filter, searchTerm);
    List<ContactModelDTO> dtos = new ArrayList<>();
    for (Contact contact : contacts) {
      try{
        dtos.add(contactMapper.contactToContactModelDTO(contact));

      }catch(Exception e){
        log.error(e.getMessage());
      }
    }
    return dtos;
  }

  @Override
  public List<ContactNameModelDTO> getContactNames(ContactAgentFilterDTO filter, String searchTerm) {
    List<Contact> contacts = getContacts(filter, searchTerm);
    return contacts.stream().map(contactMapper::contactToContactNameModelDTO).collect(Collectors.toList());

  }

  @Override
  public List<EntityResponseModelDTO<ContactMiniModelDTO,KycContactModelDTO>> getKycForLLM(ContactAgentFilterDTO filter) {
    List<Contact> contacts = getContacts(filter, null);
    return contacts.stream()
            .map(contact -> {
              ContactMiniModelDTO contactModelDTO = contactMapper.contactToContactMiniModelDTO(contact);
              KycContactModelDTO kyc = contactMapper.kycContactToKycContactModelDTO(contact.getKyc());
              return new EntityResponseModelDTO<>(contactModelDTO, kyc);
            })
            .toList();
  }



}
