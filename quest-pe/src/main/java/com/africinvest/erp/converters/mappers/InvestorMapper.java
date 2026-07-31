package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.deal.RevisionModelDTO;
import com.africinvest.erp.agentic.model.investor.*;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.followUp.FollowUp;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomFieldset;
import com.africinvest.erp.domain.formBuilder.FieldOption;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.investor.BenificialOwner;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.KYCInvestor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.parameter.Region;
import com.africinvest.erp.domain.relations.BidirectionalRelation;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.formBuilder.FieldOptionDto;
import com.africinvest.erp.dto.investor.*;
import com.africinvest.erp.dto.relations.DynamicRelationDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.views.InvestorView;
import org.jsoup.Jsoup;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", config = GlobalMapperConfig.class, uses = {RelationMapper.class, ParameterMapper.class,
    AfricinvestEntityMapper.class, AIUserMapper.class,
    ContactMapper.class, SubmittedFormMapper.class,
    LocationMapper.class, DocumentMapper.class, AddressMapper.class})
public abstract class InvestorMapper {

  @Autowired
  protected AddressMapper addressMapper;

  @Autowired
  protected AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  @Autowired
  protected CompanyRepository companyRepository;

  @Autowired
  private DocumentMapper documentMapper;

  @Autowired
  private ContactRepository contactRepository;

  @Mapping(target = "fullAddress", source = "investor", qualifiedByName = "getFullAddressFromInvestor")
  @Mapping(target = "kyc", source = "kycInvestor")
  @Mapping(target = "name", source = "investor", qualifiedByName = "getNameInvestor")
  public abstract InvestorDto investorToInvestorDto(Investor investor);

  @Named("investorToInvestorMemberDto")
  @Mapping(target = "fullAddress", source = "investor", qualifiedByName = "getFullAddressFromInvestor")
  @Mapping(target = "kyc", source = "kycInvestor")
  @Mapping(target = "name", source = "investor", qualifiedByName = "getNameInvestor")
  @Mapping(target = "image", source = "investor", qualifiedByName = "getInvestorImage")
  public abstract InvestorMemberDto investorToInvestorMemberDto(Investor investor);

  @Mapping(target = "name", expression = "java(view.getInvestorEntity() != null ? view.getInvestorEntity().getName() : view.getShortName())")
  @Mapping(target = "category", expression = "java(view.getCategory() != null ? view.getCategory().getValue() : null)")
  @Mapping(target = "countries", expression = "java(view.getCountries() != null ? view.getCountries().stream().map(c -> c.getName()).collect(java.util.stream.Collectors.toList()) : java.util.List.of())")
  public abstract InvestorDetailsDTO investorViewDtoTOInvestorDetailsDTO( InvestorViewDto view) ;

  public abstract List<InvestorDetailsDTO> investorViewDtoTOInvestorDetailsDTO( List<InvestorViewDto> view) ;

  @Mapping(target = "name",      source = "investor", qualifiedByName = "getInvestorDetailsName")
  @Mapping(target = "status",    source = "status")
  @Mapping(target = "category",  source = "investor", qualifiedByName = "getInvestorDetailsCategory")
  @Mapping(target = "countries", source = "investor", qualifiedByName = "getInvestorDetailsCountries")
  @Mapping(target = "about",     source = "about")
  public abstract InvestorDetailsDTO investorToInvestorDetailsDTO(Investor investor);

  @Named("getInvestorDetailsName")
  protected String getInvestorDetailsName(Investor investor) {
    if (investor.getInvestorEntity() != null) {
      return investor.getInvestorEntity().getName();
    }
    return null;
  }

  @Named("getInvestorDetailsCategory")
  protected String getInvestorDetailsCategory(Investor investor) {
    if (investor.getInvestorCategory() != null) {
      return investor.getInvestorCategory().getValue();
    }
    return null;
  }

  @Named("getInvestorDetailsCountries")
  protected List<String> getInvestorDetailsCountries(Investor investor) {
    if (investor.getCountries() == null) {
      return List.of();
    }
    return investor.getCountries().stream()
            .map(c -> c.toLocationDto().getName())
            .filter(n -> n != null && !n.isBlank())
            .collect(java.util.stream.Collectors.toList());
  }


  @Mapping(target = "shortName", source = "investor.investorEntity.name")
  @Mapping(target = "category", source = "investorCategory")
  public abstract InvestorGridDto investorToInvestorGridDto(Investor investor);

  @Mapping(target = "category", source = "investorCategory")
  @Mapping(target = "shortName", source = "investor.investorEntity.name")
  public abstract InvestorViewDto investorViewToInvestorViewDto(InvestorView investor);


  public abstract Investor investorNameDtoToInvestor(InvestorNameDto investorNameDto);

  public abstract Investor investorNameVehiclesDtoToInvestor(InvestorNameVehiclesDto investor);


  public abstract InvestorNameDto investorToInvestorNameDto(Investor investor);


  @Mapping(target = "investorEntity", source = "africinvestEntity")
  public abstract InvestorNameDto africinvestEntitySummaryToInvestorNameDto(
      AfricinvestEntitySummary africinvestEntitySummary);

  public abstract KYCInvestorDto kycInvestorToKYCInvestorDto(KYCInvestor kycInvestor);


  public abstract BenificialOwnerDto benificialOwnerToBenificialOwnerDto(
      BenificialOwner benificialOwner);


  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "benificialOwners", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  public abstract KYCInvestor kycInvestorDtoToKYCInvestor(KYCInvestorDto kycInvestorDto);


  @Mapping(target = "countries", ignore = true)
  @Mapping(target = "placementAgent", ignore = true)
  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  @Mapping(target = "fullAddress", ignore = true)
  @Mapping(target = "shortName", ignore = true)
  @Mapping(target = "institutionName", ignore = true)
  @Mapping(target = "addresses", ignore = true)
  public abstract Investor investorDtoToInvestor(InvestorDto investorDto);

  @Named("investorMemberDtoToInvestor")
  @Mapping(target = "countries", ignore = true)
  @Mapping(target = "placementAgent", ignore = true)
  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  @Mapping(target = "fullAddress", ignore = true)
  @Mapping(target = "shortName", ignore = true)
  @Mapping(target = "institutionName", ignore = true)
  @Mapping(target = "addresses", ignore = true)
  public abstract Investor investorMemberDtoToInvestor(InvestorMemberDto investorMemberDto);

  @Named("getFullAddressFromInvestor")
  protected AddressDto getFullAddressFromInvestor(Investor investor) {
    if (investor.getFullAddress() != null) {
      AddressDto addressDto = addressMapper.addressToAddressDto(investor.getFullAddress());
      /** to be deleted after redmed local version**/
      if (addressDto.getAddress() != null) {
        addressDto
            .setAddress(Jsoup.parse(addressDto.getAddress()).text());
      }
      return addressDto;
      /** **/
    } else {
      return (new AddressDto());
    }
  }

  @Named("getNameInvestor")
  protected String getNameInvestor(Investor investor) {
    String name = null;
    if (investor.getSummary() != null) {
      name = investor.getSummary().getName();
    } else if (investor.getInvestorEntity() != null && investor.getInvestorEntity() != null) {
      name = investor.getInvestorEntity().getName();
    }
    return name;
  }

  @Named("getInvestorImage")
  protected DocumentDto getInvestorImage(Investor investor) {
    if (investor.getInvestorEntity() != null && investor.getInvestorEntity() != null) {
      if (investor.getInvestorEntity().getType().equals(AfricinvestEntityEnumType.COMPANY)) {
        Company company = companyRepository.findById(investor.getInvestorEntity().getId()).orElse(null);
        return company != null ? documentMapper.documentToDocumentDto(company.getCompanyLogo()) : null;
      } else if (investor.getInvestorEntity().getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        Contact contact = contactRepository.findById(investor.getInvestorEntity().getId()).orElse(null);
        return contact != null ? documentMapper.documentToDocumentDto(contact.getProfilePicture()) : null;

      }
      return null;
    }
    return null;
  }

  // Parameter entity → OptionModelDto
  @Mapping(target = "value", source = "value")
  @Mapping(target = "type", expression = "java(parameter.getType() != null ? parameter.getType().name() : null)")
  public abstract OptionModelDTO parameterToOptionModelDto(Parameter parameter);

  // Region entity → OptionModelDto
  @Mapping(target = "value", source = "name")
  @Mapping(target = "type", constant = "REGION")
  public abstract OptionModelDTO regionToOptionModelDto(Region region);

  // FieldOption entity → FieldOptionModelDto
  public abstract FieldOptionModelDTO fieldOptionToFieldOptionModelDto(FieldOption fieldOption);

  // FieldOptionDto → FieldOptionModelDto
  protected FieldOptionModelDTO fieldOptionDtoToFieldOptionModelDto(FieldOptionDto dto) {
    if (dto == null) return null;
    FieldOptionModelDTO opt = new FieldOptionModelDTO();
    opt.setOptionName(dto.getOptionName());
    return opt;
  }

  // CustomField entity → FieldModelDto (no values)
  @Mapping(target = "fieldType", expression = "java(customField.getFieldType() != null ? customField.getFieldType().name() : null)")
  @Mapping(target = "options", source = "options")
  @Mapping(target = "subFields", source = "subFields")
  @Mapping(target = "values", ignore = true)
  public abstract FieldModelDTO customFieldToFieldModelDto(CustomField customField);

  // CustomFieldDto → FieldModelDto (with values)
  @Mapping(target = "fieldName", source = "fieldName")
  @Mapping(target = "frenchFieldName", source = "frenchFieldName")
  @Mapping(target = "required", source = "required")
  @Mapping(target = "formula", source = "formula")
  @Mapping(target = "fieldType", expression = "java(dto.getFieldType() != null ? dto.getFieldType().name() : null)")
  @Mapping(target = "options", source = "options")
  @Mapping(target = "subFields", source = "subFields")
  @Mapping(target = "values", expression = "java(dto.getCustomFieldValues() != null ? dto.getCustomFieldValues().stream().flatMap(cfv -> cfv.getValues().stream()).map(sv -> sv.getValue()).filter(v -> v != null && !v.isEmpty()).collect(java.util.stream.Collectors.toList()) : new java.util.ArrayList<>())")
  public abstract FieldModelDTO customFieldDtoToFieldModelDto(CustomFieldDto dto);

  // CustomFieldset entity → FieldSetModelDto
  @Mapping(target = "fieldsetName", source = "fieldsetName")
  @Mapping(target = "fields", source = "fields")
  public abstract FieldSetModelDTO customFieldsetToFieldSetModelDto(CustomFieldset customFieldset);

  // named helpers
  protected String locationToString(Location location) {
    if (location == null) return null;
    return location.toLocationDto().getName();
  }

  protected String aiUserToString(AIUser user) {
    if (user == null) return null;
    return user.getFirstName() + " " + user.getLastName();
  }

  protected String africinvestEntityToString(AfricinvestEntity entity) {
    if (entity == null) return null;
    return entity.toAfricinvestEntityDto().getName();
  }

  // Address → InvestorAddressModelDto
  @Mapping(target = "address", source = "address")
  @Mapping(target = "city", source = "city")
  @Mapping(target = "country", expression = "java(address.getCountry() != null ? address.getCountry().toLocationDto().getName() : null)")
  @Mapping(target = "state", source = "state")
  @Mapping(target = "zipCode", source = "zip")
  public abstract InvestorAddressModelDTO addressToInvestorAddressModelDTO(Address address);

  // Investor → InvestorMainModelDto
  @Mapping(target = "name", source = "investorEntity.name")
  @Mapping(target = "status", expression = "java(investor.getStatus() != null ? investor.getStatus().name() : null)")
  @Mapping(target = "investorType", expression = "java(investor.getInvestorType() != null ? investor.getInvestorType().name() : null)")
  @Mapping(target = "investorCategory", expression = "java(investor.getInvestorCategory() != null ? investor.getInvestorCategory().getValue() : null)")
  @Mapping(target = "establishmentDate", expression = "java(investor.getEstablishmentDate() != null ? investor.getEstablishmentDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString() : null)")
  @Mapping(target = "countries", source = "countries")
  @Mapping(target = "investorOwners", source = "investorOwners")
  @Mapping(target = "placementAgent", source = "placementAgent")
  @Mapping(target = "address", source = "fullAddress")
  @Mapping(target = "investorCategories", ignore = true)
  @Mapping(target = "regions", ignore = true)
  public abstract InvestorMainModelDTO investorToInvestorMainModelDTO(Investor investor);

  // InvestorMetrics → InvestorOverviewModelDto
  @Mapping(target = "committed", source = "commitment")
  @Mapping(target = "nbOfCompanies", source = "companiesNumber")
  @Mapping(target = "nbOfCurrentCompanies", source = "currentCompaniesNumber")
  @Mapping(target = "cutOffDate", ignore = true)
  public abstract InvestorOverviewModelDTO investorMetricsToInvestorOverviewModelDTO(InvestorMetrics metrics);

  // BeneficialOwner → BeneficialOwnerModelDto
  @Mapping(target = "name", expression = "java(beneficialOwner.getName() != null ? beneficialOwner.getName().toAfricinvestEntityDto().getName() : null)")
  @Mapping(target = "owned", source = "owned")
  @Mapping(target = "usPerson", source = "usPerson")
  public abstract BeneficialOwnerModelDTO beneficialOwnerToModelDTO(BenificialOwner beneficialOwner);

  // KYCInvestor → InvestorKycModelDto
  @Mapping(target = "kycRisk", expression = "java(kycInvestor.getKycRisk() != null ? kycInvestor.getKycRisk().getValue() : null)")
  @Mapping(target = "beneficialOwners", source = "benificialOwners")
  @Mapping(target = "kycRiskTypes", ignore = true)
  @Mapping(target = "kycRevisions", ignore = true)
  public abstract InvestorKycModelDTO kycInvestorToInvestorKycModelDTO(KYCInvestor kycInvestor);

  // CustomRevisionEntity → RevisionModelDto
  @Mapping(target = "revisionDate", expression = "java(new java.util.Date(entity.getTimestamp()))")
  @Mapping(target = "responsibleName", expression = "java(entity.getUser() != null ? entity.getUser().getFirstName() + \" \" + entity.getUser().getLastName() : null)")
  @Mapping(target = "operationType", ignore = true)
  public abstract RevisionModelDTO customRevisionEntityToRevisionModelDTO(CustomRevisionEntity entity);

  @Mapping(target = "type",           source = "type.value")
  @Mapping(target = "startDate",      source = "startDate",  qualifiedByName = "investorconvertDateToString")
  @Mapping(target = "endDate",        source = "endDate",    qualifiedByName = "investorconvertDateToString")
  @Mapping(target = "reminderBefore", source = "reminderBefore")
  @Mapping(target = "description",    source = "description")
  @Mapping(target = "name",           ignore = true)
  @Mapping(target = "scope",          ignore = true)
  @Mapping(target = "ruleOfActivation", ignore = true)
  @Mapping(target = "assignees",      ignore = true)
  public abstract AlertModelDTO alertToAlertModelDTO(Alert alert);

  @Mapping(target = "name",             source = "name")
  @Mapping(target = "scope",            source = "rule.scope.name")
  @Mapping(target = "ruleOfActivation", source = "rule.label")
  @Mapping(target = "assignees",        source = "complianceAlert", qualifiedByName = "getComplianceAssignees")
  @Mapping(target = "type",             ignore = true)
  @Mapping(target = "startDate",        ignore = true)
  @Mapping(target = "endDate",          ignore = true)
  @Mapping(target = "reminderBefore",   ignore = true)
  @Mapping(target = "description",      ignore = true)
  public abstract AlertModelDTO complianceAlertToAlertModelDTO(ComplianceAlert complianceAlert);

  @Named("getComplianceAssignees")
  public List<String> getComplianceAssignees(ComplianceAlert alert) {
    if (alert.getAssignees() == null) return new ArrayList<>();
    return alert.getAssignees().stream()
            .map(a -> {
              if (a.getAssignee() != null && a.getAssignee().getSummary() != null) {
                return a.getAssignee().getSummary().getName();
              }
              return a.getName();
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
  }
  @Named("investorconvertDateToString")
  public String convertDateToString(Date date) {
    return date != null ? new SimpleDateFormat("dd/MM/yyyy").format(date) : null;
  }
  @Mapping(target = "fundName",      source = "fund.shortName")
  @Mapping(target = "vehicle",       source = "vehicle.name")
  @Mapping(target = "fundRaising",   source = "fundRaising",   qualifiedByName = "contactListToNames")
  @Mapping(target = "acMember",      source = "acMember",      qualifiedByName = "contactListToNames")
  @Mapping(target = "proxyAcMember", source = "proxyAcMember", qualifiedByName = "contactListToNames")
  @Mapping(target = "signatory",     source = "signatory",     qualifiedByName = "contactListToNames")
  @Mapping(target = "monitoring",    source = "monitoring",    qualifiedByName = "contactListToNames")
  @Mapping(target = "administration",source = "administration",qualifiedByName = "contactListToNames")
  @Mapping(target = "capitalCalls",  source = "capitalCalls",  qualifiedByName = "contactListToNames")
  @Mapping(target = "legal",         source = "legal",         qualifiedByName = "contactListToNames")
  public abstract ContactInvestorModelDTO fundContactsToContactInvestorModelDTO(FundContacts fundContacts);

  @Named("contactListToNames")
  public List<String> contactListToNames(List<Contact> contacts) {
    if (contacts == null) return new ArrayList<>();
    return contacts.stream()
            .map(c -> c.getFirstName() + " " + c.getLastName())
            .collect(Collectors.toList());
  }


  @Mapping(target = "status", expression = "java(followUp.getStatus() != null ? followUp.getStatus().getValue() : null)")
  @Mapping(target = "relatedToNames",   expression = "java(mapRelatedToNames(followUp.getRelatedTo()))")
  @Mapping(target = "responsibleNames", expression = "java(mapResponsibleNames(followUp.getResponsibles()))")
  @Mapping(target = "dueDate", expression = "java(followUp.getDueDate() != null ? new java.text.SimpleDateFormat(\"dd/MM/yyyy\").format(followUp.getDueDate()) : null)")  // ✅
  public abstract FollowUpModelDTO followUpToFollowUpModelDto(FollowUp followUp);

  protected Set<String> mapRelatedToNames(Set<AfricinvestEntitySummary> relatedTo) {
    if (relatedTo == null) return Collections.emptySet();
    return relatedTo.stream()
            .filter(Objects::nonNull)
            .map(AfricinvestEntitySummary::getName)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
  }

  protected Set<String> mapResponsibleNames(Set<AIUser> responsibles) {
    if (responsibles == null) return Collections.emptySet();
    return responsibles.stream()
            .filter(Objects::nonNull)
            .map(u -> u.getFirstName() + " " + u.getLastName())
            .collect(Collectors.toSet());
  }


  @Mapping(target = "entity",       expression = "java(resolveLinkedEntityName(dynamicLink))")
  @Mapping(target = "entityType",   expression = "java(resolveLinkedEntityType(dynamicLink))")
  @Mapping(target = "relationType", expression = "java(dynamicLink.getLinkType() + (dynamicLink.getLinkSubType() != null ? \" (\" + resolveSubTypeLabel(dynamicLink.getLinkSubType()) + \")\" : \"\"))") // ✅
  @Mapping(target = "description",  ignore = true)
  public abstract DynamicRelationModelDTO dynamicLinkToDynamicRelationModelDTO(DynamicLink dynamicLink);
  protected String resolveLinkedEntityName(DynamicLink dl) {
    if (dl.getEntityName() != null) return dl.getEntityName(); // ✅ moved to top
    if (dl.getContact()     != null) return dl.getContact().getFirstName() + " " + dl.getContact().getLastName();
    if (dl.getCompany()     != null) return dl.getCompany().getShortName();
    if (dl.getFund()        != null) return dl.getFund().getShortName();
    if (dl.getInvestor()    != null) return dl.getInvestor().getInvestorEntity() != null ? dl.getInvestor().getInvestorEntity().getName() : null;
    if (dl.getFundRaising() != null) return dl.getFundRaising().getFundName() != null ? dl.getFundRaising().getFundName().getShortName() : null;
    if (dl.getUser()        != null) return dl.getUser().getFirstName() + " " + dl.getUser().getLastName();
    return null;
  }

  protected String resolveLinkedEntityType(DynamicLink dl) {
    if (dl.getEntityType() != null) return dl.getEntityType().name(); // ✅ moved to top
    if (dl.getContact()     != null) return AfricinvestEntityEnumType.CONTACT.name();
    if (dl.getCompany()     != null) return AfricinvestEntityEnumType.COMPANY.name();
    if (dl.getFund()        != null) return "FUND";
    if (dl.getInvestor()    != null) return AfricinvestEntityEnumType.INVESTOR.name();
    if (dl.getFundRaising() != null) return "FUND_RAISING";
    if (dl.getUser()        != null) return AfricinvestEntityEnumType.USER.name();
    return null;
  }

  protected String resolveSubTypeLabel(String linkSubType) {
    if (linkSubType == null) return "";
    return switch (linkSubType) {
      case "TABLE.PROXY_AC_MEMBER"       -> "Proxy AC Member";
      case "TABLE.AC_MEMBER"             -> "AC Member";
      case "FUND.FUND_ITEMS.FUNDRAISING" -> "FundRaising";
      default -> linkSubType;
    };
  }

  @Mapping(target = "entity",       source = "relationOwner.name")
  @Mapping(target = "entityType",   ignore = true)
  @Mapping(target = "relationType", expression = "java(relation.getOwnerLink())")
  @Mapping(target = "description",  source = "description")
  public abstract DynamicRelationModelDTO bidirectionalRelationToModelDTO(BidirectionalRelation relation);

  // Investor entity → InvestorSearchResultModelDto
  @Mapping(target = "name", source = "investorEntity.name")
  @Mapping(target = "status", expression = "java(investor.getStatus() != null ? investor.getStatus().name() : null)")
  @Mapping(target = "category", expression = "java(investor.getInvestorCategory() != null ? investor.getInvestorCategory().getValue() : null)")
  public abstract InvestorSearchResultModelDTO investorToInvestorSearchResultModelDto(Investor investor);

  // InvestorPortalFundPerformance → FundPerformanceModelDto
  @Mapping(target = "currency", source = "currency")
  public abstract FundPerformanceModelDTO fundPerformanceToFundPerformanceModelDto(
          InvestorPortalFundPerformance fundPerformance);

  // InvestorPortalFundChartPerformanceDto → FundChartPerformanceModelDto
  public abstract FundChartPerformanceModelDTO fundChartPerformanceToFundChartPerformanceModelDto(
          InvestorPortalFundChartPerformanceDto dto);

  // PortfolioPerformanceSimulation → PortfolioSimulationModelDto
  public abstract PortfolioSimulationModelDTO simulationToPortfolioSimulationModelDto(
          PortfolioPerformanceSimulation simulation);

  // DealPortfolioWithPerformanceSimulationDto → DealPortfolioModelDto
  @Mapping(target = "localCurrency", source = "localCurrency.name")
  @Mapping(target = "foreignCurrency", source = "foreignCurrency.name")
  @Mapping(target = "investmentType", expression = "java(dto.getInvestmentType() != null ? dto.getInvestmentType().name() : null)")
  @Mapping(target = "portfolioSimulation", source = "portfolioSimulation")
  public abstract DealPortfolioModelDTO dealPortfolioToModelDto(
          DealPortfolioWithPerformanceSimulationDto dto);

  // InvestorMetrics → InvestorMetricsModelDto
  public abstract InvestorMetricsModelDto investorMetricsToModelDto(InvestorMetrics metrics);

  // ReportingDistributionDto → DistributionModelDto
  @Mapping(target = "nodes", source = "nodes")
  public abstract DistributionModelDTO reportingDistributionToModelDto(ReportingDistributionDto dto);


  @Mapping(source = "entityName",  target = "entity")
  @Mapping(source = "linkType",    target = "relationType")
  @Mapping(source = "description", target = "description")
  @Mapping(source = "entityType",  target = "entityType", qualifiedByName = "entityTypeToString")
  public abstract DynamicRelationModelDTO dynamicRelationDtoToDynamicRelationModelDTO(DynamicRelationDto dto);

  public abstract List<DynamicRelationModelDTO> dynamicRelationDtoListToDynamicRelationModelDTOList(Collection<DynamicRelationDto> dtos);

  @Named("entityTypeToString")
  static String entityTypeToString(AfricinvestEntityEnumType entityType) {
    return entityType != null ? entityType.name() : null;
  }

}
