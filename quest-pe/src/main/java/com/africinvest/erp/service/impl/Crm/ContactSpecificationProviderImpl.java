package com.africinvest.erp.service.impl.Crm;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.DealCompanyParametersMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactFilterDto;
import com.africinvest.erp.dto.crm.ContactAgentFilterDTO;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.dynmicLink.DynamicCategoryDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.repository.specification.ContactAgentSpecification;
import com.africinvest.erp.repository.specification.ContactSpecification;
import com.africinvest.erp.service.Crm.IContactSpecificationProvider;
import com.africinvest.utils.SpecificationUtilsService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactSpecificationProviderImpl implements IContactSpecificationProvider {

  private final SessionBean sessionBean;
  private final ParameterMapper parameterMapper;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final SpecificationUtilsService specificationUtilsService;

  @Override
  @Transactional
  public Specification<Contact> getContactFromSpecification(
      ContactFilterDto filter, SpecificationConfig specificationConfig, AIUser... user) {
    specificationConfig.setSearchFields(
        Arrays.asList(
            "firstName",
            "lastName",
            "employerShortcut.name",
            "employerShortcut.subType",
            "jobTitle",
            "info.value",
            "contactOwnerShortcut.name",
            "tags.name"));
    Specification<Contact> specification;
    ContactSpecification contactSpecification;

    if (sessionBean.getUser() != null) {
      contactSpecification = getContactSpecification(filter);
      specification =
          setCategoryContactSpecification(filter, specificationConfig, contactSpecification);
    } else {
      contactSpecification = getContactSpecification(filter, user);
      specification =
          setCategoryContactSpecification(filter, specificationConfig, contactSpecification);
    }
    return specification;
  }

  @Override
  public Specification<Contact> getContactSpecificationFromFilter(ContactAgentFilterDTO filter, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
            Arrays.asList(
                    // Identity
                    "firstName",
                    "lastName",

                    // Contact info
                    "mainMail",
                    "mainPhone",
                    "info.value",


                    // Professional
                    "jobTitle",
                    "job.value",
                    "office.officeName",

                    // Employer
                    "employerShortcut.name",
                    "employerShortcut.subType",

                    // Tags & ownership
                    "tags.name",
                    "contactOwnerShortcut.name",

                    // Geography
                    "addresses.country.name",

                    // Free text / rich fields
                    "background",
                    "howDoWeMeet",

                    // social media
                    "linkedInLink",
                    "instagramLink",
                    "whatsappNumber"
            ));
    AIUser currentUser = sessionBean.getUser();
    ContactAgentSpecification contactAgentSpecification = new ContactAgentSpecification(filter, currentUser);
    return Specification.where(new EntitySpecification<Contact>(contactAgentSpecification, specificationConfig));
  }

  private ContactSpecification getContactSpecification(ContactFilterDto filter, AIUser... user) {
    List<Parameter> typeFilter = new ArrayList<>();
    List<Parameter> jobTitleFilter = new ArrayList<>();
    List<Office> officeInChargeFilter = new ArrayList<>();
    List<AfricinvestEntity> linkedToFilter = new ArrayList<>();
    List<Long> employedByFilter = new ArrayList<>();
    List<Long> relatedToFilter = new ArrayList<>();
    List<Long> tagsFilter = new ArrayList<>();
    List<Long> relatedCompanyInvestorFilter = new ArrayList<>();
    List<Long> locationFilter = new ArrayList<>();
    List<Location> locationDataBase = new ArrayList<>();
    List<Long> categories = new ArrayList<>();
    AIUser currentUser;
    if (sessionBean.getUser() != null) {
      currentUser = sessionBean.getUser();
    } else {
      currentUser = Arrays.stream(user).findFirst().get();
    }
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
    locationFilter = getLocationFilterIds(filter, locationDataBase);
    ContactSpecification result =
        new ContactSpecification(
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
    result.setInvestorContact(filter.isInvestorContacts());
    return result;
  }

  private List<Long> getLocationFilterIds(ContactFilterDto filter, List<Location> locationDataBase) {
    List<Long> locationFilter = new ArrayList<>();
    for (LocationDto location : filter.getLocations()) {
      locationFilter.add(location.getId());
    }
    locationFilter = specificationUtilsService.getLocationFilter(locationFilter);
    return locationFilter;
  }

  private Specification<Contact> setCategoryContactSpecification(
      ContactFilterDto filter,
      SpecificationConfig specificationConfig,
      ContactSpecification contactSpecification) {
    Specification<Contact> specification;

    if (filter.getCategories() != null && !filter.getCategories().isEmpty()) {
      List<DynamicCategoryDto> filterCategorylist = filter.getCategories().stream().toList();
      contactSpecification.setDynamicCategories(filterCategorylist);
    }

    specification =
        Specification.where(
            new EntitySpecification<Contact>(contactSpecification, specificationConfig));
    return specification;
  }
}
