package com.africinvest.erp.service.impl.Crm;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ContactMobileMapper;
import com.africinvest.erp.converters.mappers.DealCompanyParametersMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactFilterDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.exception.ContactNotFoundException;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.specification.ContactSpecification;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.service.Crm.IContactMobileService;
import com.africinvest.mobile.dto.crm.ContactGridMobileDto;
import com.africinvest.mobile.dto.crm.ContactMobileDto;
import com.africinvest.utils.SpecificationUtilsService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactMobileServiceImpl implements IContactMobileService {

  private static final String HIDE_EMAIL_OPERATION = "hidePrivateEmail";
  private static final String HIDE_PHONE_OPERATION = "hidePrivatePhone";

  private final ContactRepository contactRepository;

  private final SessionBean sessionBean;

  private final ParameterMapper parameterMapper;

  private final DealCompanyParametersMapper dealCompanyParametersMapper;

  private final OperationRepository operationRepository;

  private final RoleRepository roleRepository;

  private final ContactMobileMapper contactMobileMapper;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  private final SpecificationUtilsService specificationUtilsService;


  @Override
  @Transactional
  public ContactMobileDto getContactMobile(Long id) throws ContactNotFoundException {
    Contact contact = contactRepository.findById(id).orElse(null);
    if (contact == null) {
      throw new ContactNotFoundException();
    } else {
      ContactMobileDto dto = contactMobileMapper.contactToContactMobileDto(contact);
      if (contact.getInfo() != null) {
        for (ContactInfo info : contact.getInfo()) {
          if (info.getInfoType() != null
              && info.getInfoType().compareTo(ContactInfoEnum.EMAIL) == 0) {
            if (info.isExclusive()) {
              dto.setHasPrivateEmail(true);
            }
            if (info.isMain()) {
              dto.setHasMainEmail(true);
            }
          } else {

            if (info.isExclusive()) {
              dto.setHasPrivatePhone(true);
            }
            if (info.isMain()) {
              dto.setHasMainPhone(true);
            }
          }
        }
      }
      return dto;
    }
  }

  @Override
  public ResultListWrapper<ContactGridMobileDto> getContactPageMobile(
      ContactFilterDto filter, PageRequest page, SpecificationConfig specificationConfig) {
    ResultListWrapper<Contact> result =
        getContactFromSpecification(filter, page, specificationConfig);
    List<Contact> contacts = (List) result.getResults();
    List<ContactGridMobileDto> contactsDto = new ArrayList<>();
    for (Contact contact : contacts) {
      ContactGridMobileDto dto = contactMobileMapper.contactToContactGridMobileDto(contact);
      if (contact.getInfo() != null) {
        for (ContactInfo info : contact.getInfo()) {
          if (info.isMain() && ContactInfoEnum.EMAIL.equals(info.getInfoType())) {
            if (!info.isExclusive() || isVisibleForLoggedUser(ContactInfoEnum.EMAIL)) {
              dto.setMainEmail(info.getValue());
            }
          }
        }
      }
      contactsDto.add(dto);
    }
    return new ResultListWrapper<>(result.getCount(), contactsDto);
  }

  @Transactional
  public ResultListWrapper<Contact> getContactFromSpecification(
      ContactFilterDto filter, PageRequest page, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList(
            "firstName",
            "lastName",
            "employerShortcut.name",
            "employerShortcut.subType",
            "office",
            "linkedTo",
            "jobTitle",
            "info.value",
            "contactOwnerShortcut.name"));
    Specification<Contact> specification =
        Specification.where(
            new EntitySpecification<Contact>(getContactSpecification(filter), specificationConfig));
    List<Contact> contacts = contactRepository.findAll(specification, page).getContent();
    Long count = contactRepository.count(specification);
    return new ResultListWrapper<>(count, contacts);
  }

  private ContactSpecification getContactSpecification(ContactFilterDto filter) {
    List<Parameter> typeFilter = new ArrayList<>();
    List<Parameter> jobTitleFilter = new ArrayList<>();
    List<Office> officeInChargeFilter = new ArrayList<>();
    List<AfricinvestEntity> linkedToFilter = new ArrayList<>();
    List<Long> employedByFilter = new ArrayList<>();
    List<Long> relatedToFilter = new ArrayList<>();
    List<Long> tagsFilter = new ArrayList<>();
    List<Long> relatedCompanyInvestorFilter = new ArrayList<>();
    List<Long> locationFilter = new ArrayList<>();
    List<Long> categories = new ArrayList<>();
    AIUser currentUser = sessionBean.getUser();
    for (ParameterDto param : filter.getTypes()) {
      typeFilter.add(parameterMapper.parameterDtoToParameter(param));
    }
    for (ParameterDto param : filter.getJobTitles()) {
      jobTitleFilter.add(parameterMapper.parameterDtoToParameter(param));
    }
    officeInChargeFilter.addAll(dealCompanyParametersMapper.officeDtoListToOfficeList(filter.getOfficesInCharge()));
    for (AfricinvestEntityDto entityDto : filter.getLinkedTo()) {
      linkedToFilter.add(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(entityDto));
    }
    for (AfricinvestEntityDto param : filter.getEmployedBy()) {
      employedByFilter.add(param.getId());
    }
    for (AfricinvestEntityDto param : filter.getRelatedTo()) {
      relatedToFilter.add(param.getId());
    }
    for (AfricinvestEntityDto param : filter.getTags()) {
      tagsFilter.add(param.getId());
    }
    for (AfricinvestEntityDto param : filter.getRelatedCompanyInvestor()) {
      relatedCompanyInvestorFilter.add(param.getId());
    }
    for (LocationDto location : filter.getLocations()) {
      locationFilter.add(location.getId());
    }
    locationFilter = specificationUtilsService.getLocationFilter(locationFilter);

    return new ContactSpecification(
        filter.getFirstName().toUpperCase(),
        filter.getOtherJobTitle(),
        filter.getLastName(),
        typeFilter,
        officeInChargeFilter,
        linkedToFilter,
        jobTitleFilter,
        employedByFilter,
        relatedToFilter,
        tagsFilter,
        locationFilter,
        relatedCompanyInvestorFilter,
        currentUser,
        categories,
        !filter.getCategories().isEmpty(),
        filter.getMainContactsByCompanies());

  }

  @Transactional
  public boolean isVisibleForLoggedUser(ContactInfoEnum infoType) {
    boolean visible = true;
    AIUser currentUser = sessionBean.getUser();
    Operation operation =
        (infoType.equals(ContactInfoEnum.EMAIL))
            ? operationRepository.findByOperation(HIDE_EMAIL_OPERATION)
            : operationRepository.findByOperation(HIDE_PHONE_OPERATION);
    for (Role role : currentUser.getRoles()) {
      List<GrantedAuthority> operations = new ArrayList<>();
      operations.addAll(role.getOperations());
      Role currentRole = roleRepository.findById(role.getId()).orElse(null);
      if (operations.contains(operation) && visible) {
        visible =
            (infoType.equals(ContactInfoEnum.EMAIL))
                ? currentRole.getEmailBlacklist().contains(currentUser)
                : currentRole.getPhoneBlacklist().contains(currentUser);
      }
    }
    return visible;
  }
}
