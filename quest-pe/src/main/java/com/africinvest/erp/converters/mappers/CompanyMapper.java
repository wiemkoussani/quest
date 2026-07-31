package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.committee.CommitteMembership;
import com.africinvest.erp.domain.committee.CommitteeMember;
import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.*;
import com.africinvest.erp.agentic.model.deal.AffiliateDealModelDTO;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deliverable.MetricConfiguration;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.domain.esg.ESGActionPlanHistory;
import com.africinvest.erp.agentic.model.deal.ESGActionPlanModelDTO;
import com.africinvest.erp.domain.fund.Action;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.shareholding.Shareholding;
import com.africinvest.erp.domain.shareholding.ShareholdingStats;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.domain.workflow.TaskFormCompanyFields;
import com.africinvest.erp.dto.committee.*;
import com.africinvest.erp.dto.company.*;
import com.africinvest.erp.dto.crm.ContactInfoDto;
import com.africinvest.erp.dto.deal.DealCompanyOverviewDto ;
import com.africinvest.erp.dto.deal.DealGridDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.deal.overview.CompanySizeDto;
import com.africinvest.erp.dto.deal.overview.OverviewCompanyProfileDto;
import com.africinvest.erp.dto.esg.ESGActionPlanDto;
import com.africinvest.erp.dto.fund.ActionDto;
import com.africinvest.erp.agentic.model.deal.ActionModelDTO;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.investor.InvestorPortalCompanyDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.dto.shareholding.ShareholderDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStatsDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStatsModelDTO;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.EventCalendarCategoryEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.GICSParticipationRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactInfoRepository;
import com.africinvest.erp.repository.parameter.CountryRepository;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.views.DealCompanyView;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.transaction.annotation.Transactional;

@Mapper(
    config = GlobalMapperConfig.class,
    uses = {
        AIUserMapper.class,
        CommonMapperService.class,
        ParameterMapper.class,
        LocationMapper.class,
        DealMapper.class,
        GICSMapper.class,
        CurrencyMapper.class,
        ActivityMapper.class,
        AlertMapper.class,
        FundMapper.class,
        DocumentMapper.class,
        DealOverviewMapper.class,
        AddressMapper.class,
        DealCompanyMapper.class,
        AfricinvestEntityMapper.class,
        SubmittedFormMapper.class,
        DealCompanyParametersMapper.class,
        FundCashflowMapper.class,
        InvestorMapper.class,
        CapitalCallAndDistMapper.class,
        CompanyOpportunityMapper.class
    })

public abstract class CompanyMapper {

  protected final static String HIDE_EMAIL_OPERATION = "hidePrivateEmail";
  protected final static String HIDE_PHONE_OPERATION = "hidePrivatePhone";


  @Autowired
  protected CompanyRepository companyRepository;
  @Autowired
  protected GICSParticipationRepository gicsParticipationRepository;
  @Autowired
  protected ContactInfoRepository contactInfoRepository;
  @Autowired
  protected OperationRepository operationRepository;
  @Autowired
  protected RoleRepository roleRepository;
  @Autowired
  protected SessionBean sessionBean;
  @Autowired
  protected CountryRepository countryRepository;
  @Autowired
  protected AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  @Autowired
  protected GICSMapper gicsMapper;
  @Autowired
  protected ContactInfoMapper contactInfoMapper;
  @Autowired
  protected DealCompanyMapper dealCompanyMapper;
  @Autowired
  protected DealOverviewMapper dealOverviewMapper;
  @Autowired
  protected LocationMapper locationMapper;

  @Autowired
  private AfricinvestEntityMapper africinvestEntityMapper;

  @Mapping(target = "name", source = "shortName")
  @Mapping(target = "companyStatus", source = "dynamicCompanyStatus")
  @Mapping(target = "companyOwners", source = "companyOwners", qualifiedByName = "aiUserToSimpleAIUserDto")
  @Mapping(target = "country", source = "fullAddress.country")
  @Mapping(target = "identificationDate", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "sectors", ignore = true)
  @Mapping(target = "tags", ignore = true)

  public abstract CompanyDto companyToCompanyDto(Company company);

    @Mapping(target = "name", source = "shortName")
    @Mapping(target = "identificationDate", ignore = true)

    public abstract CompanyLiteDto companyToCompanyLiteDto(Company company);


  @Mapping(target = "businessDescription", source = "businessDescription", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "identificationDate", source = "identificationDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "sectorsParticipation", source = "sectors", qualifiedByName = "gicsParticipationDtoToGICSParticipationAndSave")
  @Mapping(target = "info", source = "telephones", qualifiedByName = "contactInfoDtoToContactInfoAndSave")
  @Mapping(target = "dynamicCompanyStatus", source = "status.companyStatus")
  @Mapping(target = "companyIndustry", source = "companyIndustries")
  @Mapping(target = "companyStatus", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "sectors", ignore = true)
  @Mapping(target = "tags", ignore = true)
  @Mapping(target = "country", ignore = true)
  public abstract Company companyDtoToCompany(CompanyDto dto);

  public abstract ShareholdingStatsModelDTO shareholdingStatsToShareholdingStatsModelDTO(ShareholdingStats stats);
  public abstract ShareholdingStats shareholdingStatsModelDTOToShareholdingStats(ShareholdingStatsModelDTO statsModelDTO);

  @Mapping(target = "name",       source = "shareholder.name")
  @Mapping(target = "type",       source = "type.value")
  @Mapping(target = "date",       source = "date", qualifiedByName = "convertDateToTimestamp")
  public abstract ShareholderModelDTO shareholdingToShareholderModelDto(Shareholding shareholding);

  public abstract List<ShareholderModelDTO> shareholdingsToShareholderModelDtoList(List<Shareholding> shareholdings);

  @Mapping(target = "name", source = "coInvestor", qualifiedByName = "getCoInvestorName")
  @Mapping(target = "currency", source = "currency.name")
  @Mapping(target = "instrument", source = "instrumentParam.value")
  @Mapping(target = "amount", source = "amount")
  @Mapping(target = "sourcedBy", source = "sourcedBy")
  @Mapping(target = "invited", source = "invited")
  @Mapping(target = "made", source = "made")
  @Mapping(target = "declined", source = "declined")
  public abstract CoInvestorModelDTO coInvestorToCoInvestorModelDto(CoInvestor coInvestor);
  @Named("getCoInvestorName")
  public String getCoInvestorName(CoInvestor coInvestor) {
    if (coInvestor == null || coInvestor.getName() == null) return null;
    return coInvestor.getName().toAfricinvestEntityDto().getName();
  }

  public abstract Set<CoInvestorModelDTO> coInvestorSetToCoInvestorModelDtoSet(Set<CoInvestor> coInvestors);

    @Mapping(target = "businessDescription", source = "businessDescription", qualifiedByName = "transformTextEditorString")
    @Mapping(target = "identificationDate", source = "identificationDate", qualifiedByName = "convertTimestampToDate")
    @Mapping(target = "companyStatus", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "sectors", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "country", ignore = true)
    public abstract Company companyLiteDtoToCompany(CompanyLiteDto dto);


  @Mapping(target = "sectors", source = "sectorsParticipation")
  public abstract CompanyCtkdDto companyToCompanyCtkdDto(Company company);


  @Mapping(target = "name", source = "shortName")
  @Mapping(target = "sectorsParticipation", source = "sectors")
  @Mapping(target = "sectors", ignore = true)
  public abstract Company companyCtkdDtoToCompany(CompanyCtkdDto dto);


  @Mapping(target = "name", source = "deal.company.name")
  public abstract CompanyExitStarted exitOutlookToCompanyExitStarted(ExitOutlook exit);


  @Mapping(target = "status", source = "dynamicCompanyStatus")
  @Mapping(target = "deals", source = "deals", qualifiedByName = "getCompanyDealGrids")
  @Mapping(target = "sectors", source = "sectorsParticipation")
  @Mapping(target = "countriesOfOperations", source = "countriesParticipationOfOperations")
  @Mapping(target = "incorporationDate", source = "incorporationDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "dateOfStartOfActivity", source = "dateOfStartOfActivity", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "telephones", source = "info", qualifiedByName = "getCompanyInfo")
  @Mapping(target = "companyType", source = "type")
  @Mapping(target = "companyKeys", source = "companyKeyDates")
  @Mapping(target = "companyDescription", source = "description")
  @Mapping(target = "groupIndustry", source = "companyGroupIndustry")
  @Mapping(target = "country", source = "fullAddress.country")
  @Mapping(target = "type", ignore = true)
  public abstract CompanyDetailsDto companyToCompanyDetailsDto(Company company);


  @Mapping(target = "status", source = "dynamicCompanyStatus")
  @Mapping(target = "dateOfStartOfActivity", source = "dateOfStartOfActivity", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "identificationDate", source = "identificationDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "incorporationDate", source = "incorporationDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "country", source = "fullAddress.country")
  public abstract InvestorPortalCompanyDto companyToInvestorPortalCompanyDetailsDto(
      Company company);


  @Mapping(target = "sectorsParticipation", source = "sectors")
  @Mapping(target = "countriesParticipationOfOperations", source = "countriesOfOperations")
  @Mapping(target = "incorporationDate", source = "incorporationDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "dateOfStartOfActivity", source = "dateOfStartOfActivity", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "description", source = "companyDescription")
  @Mapping(target = "companyKeyDates", source = "companyKeys")
  @Mapping(target = "companyGroupIndustry", source = "groupIndustry")
  @Mapping(target = "type", source = "companyType")
  @Mapping(target = "businessDescription", source = "businessDescription", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "sectors", ignore = true)
  @Mapping(target = "legalFiles", ignore = true)
  @Mapping(target = "deals", ignore = true)
  @Mapping(target = "countriesOfOperations", ignore = true)
  @Mapping(target = "country", ignore = true)
  public abstract Company companyDetailsDtoToCompany(CompanyDetailsDto dto);

  public Company dealCompanyOverviewDtoToCompany(DealCompanyOverviewDto dto) {
    Company company = new Company();
    company = dealCompanyOverviewDtoToCompany(company, dto);
    company = overviewCompanyProfileDtoToCompany(company, dto.getCompanyProfile());
    company = companySizeDtoToCompany(company, dto.getCompanySize());
    return company;
  }


  @Mapping(target = "id", source = "companyProfile.company.id")
  @Mapping(target = "entryMetricConfiguration", source = "companyProfile.company.id", qualifiedByName = "getMetricConfiguration")
  @Mapping(target = "anticipatedOwnership", source = "cashInOut.anticipatedOwnership")
  @Mapping(target = "businessDescription", source = "overviewMainTerms.businessDescription", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "office", source = "mainInformations.office")
  @Mapping(target = "financialsCurrency", source = "mainInformations.currency")
  @Mapping(target = "shareholdingText", source = "overviewMainTerms.shareholdingText")
  @Mapping(target = "dynamicCompanyStatus", source = "status")
  @Mapping(target = "expectedInvestmentDate", source = "dealInfo.expectedInvestmentDate")
  @Mapping(target = "equityCapitalRepresentative", source = "dealInfo.equityCapitalRepresentative")
  @Mapping(target = "keyStakeholders", source = "overviewMainTerms.keyStakeholders")
  @Mapping(target = "deals", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  @Mapping(target = "country", ignore = true)
  protected abstract Company dealCompanyOverviewDtoToCompany(@MappingTarget Company company,
      DealCompanyOverviewDto dto);


  @Mapping(target = "sectorsParticipation", source = "sectors")
  @Mapping(target = "countriesParticipationOfOperations", source = "countriesOfOperations")
  @Mapping(target = "companySector", source = "sector")
  @Mapping(target = "companyGroupIndustry", source = "groupIndustry")
  @Mapping(target = "companyIndustry", source = "industry")
  @Mapping(target = "companySubIndustry", source = "subIndustry")
  @Mapping(target = "description", source = "companyDescription")
  @Mapping(target = "countriesOfOperations", ignore = true)
  @Mapping(target = "sectors", ignore = true)
  @Mapping(target = "contacts", ignore = true)
  @Mapping(target = "tags", ignore = true)
  protected abstract Company overviewCompanyProfileDtoToCompany(@MappingTarget Company company,
      OverviewCompanyProfileDto overviewCompanyProfileDto);
  protected abstract Company companySizeDtoToCompany(@MappingTarget Company company,
      CompanySizeDto companySizeDto
  );


  @Mapping(target = "meetingDate", source = "meetingDate", qualifiedByName = "convertTimestampToDate")
  public abstract Meeting meetingDtoToMeeting(MeetingDto meetingDto);


  @Mapping(target = "meetingDate", source = "meetingDate", qualifiedByName = "convertDateToTimestamp")
  public abstract MeetingDto meetingToMeetingDto(Meeting meeting);

  @Mapping(target = "meetingDate", source = "meetingDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "type",        source = "type.value")
  @Mapping(target = "category",    source = "meetingCategory.label")
  @Mapping(target = "participants", source = "participants", qualifiedByName = "summaryNames")
  @Mapping(target = "attachments", source = "attachments")
  public abstract MeetingModelDTO meetingToMeetingModelDto(Meeting meeting);
  @Mapping(target = "name",        source = "name")
  @Mapping(target = "docDate",     source = "docDate")
  @Mapping(target = "description", source = "description")
  public abstract AttachmentModelDto documentToAttachmentModelDto(Document document);

  public abstract List<AttachmentModelDto> documentsToAttachmentModelDtoList(List<Document> documents);

  public abstract List<MeetingModelDTO> meetingsToMeetingModelDtoList(List<Meeting> meetings);

  @Named("summaryNames")
  protected List<String> summaryNames(List<AfricinvestEntitySummary> participants) {
    if (participants == null) return List.of();
    return participants.stream()
            .map(AfricinvestEntitySummary::getName)
            .toList();
  }


  @Mapping(target = "actionDate", source = "actionDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "owners", source = "owners", qualifiedByName = "aiUserToSimpleAIUserDto")
  @Mapping(target = "comments", ignore = true)
  public abstract ActionDto actionToActionDto(Action action);

  @Mapping(target = "actionDate",  source = "actionDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "owners",      source = "owners",     qualifiedByName = "ownerNames")
  @Mapping(target = "note",        source = "note")
  @Mapping(target = "comment",     source = "comment")
  @Mapping(target = "progress",    source = "progress")
  public abstract ActionModelDTO actionToActionModelDto(Action action);

  public abstract List<ActionModelDTO> actionsToActionModelDtoList(List<Action> actions);

  @Mapping(target = "name",                 source = "name.summary.name")
  @Mapping(target = "activity",             source = "activity")
  @Mapping(target = "hold",                 source = "hold")
  @Mapping(target = "boardRepresentatives", source = "boardRepresentatives", qualifiedByName = "boardRepNames")
  public abstract AffiliateDealModelDTO affiliateToAffiliateModelDto(Affiliate affiliate);

  public abstract List<AffiliateDealModelDTO> affiliatesToAffiliateModelDtoList(List<Affiliate> affiliates);

  @Named("boardRepNames")
  protected List<String> boardRepNames(List<AfricinvestEntity> reps) {
    if (reps == null) return List.of();
    return reps.stream()
            .filter(r -> r.getSummary() != null)
            .map(r -> r.getSummary().getName())
            .toList();
  }
  @Named("ownerNames")
  protected List<String> ownerNames(List<AIUser> owners) {
    if (owners == null) return List.of();
    return owners.stream()
            .map(u -> u.getFirstName() + " " + u.getLastName())
            .toList();
  }

  @Mapping(target = "actionDate", source = "actionDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "owners", ignore = true)
  @Mapping(target = "comments", ignore = true)
  @Named("actionToActionIgnoreUserDto")
  public abstract ActionDto actionToActionIgnoreUserDto(Action action);


  @Mapping(target = "actionDate", source = "actionDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "comments", ignore = true)
  public abstract Action actionDtoToAction(ActionDto actionDto);


  public abstract MeetingsAndActionsAndActivities companyToMeetingsAndActionsAndActivities(
      Company company);


  @Mapping(target = "date", source = "date", qualifiedByName = "convertDateToTimestamp")
  public abstract ShareholderDto shareholdingToShareHolderDto(Shareholding shareHolder);


  @Mapping(target = "date", source = "date", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "documents", ignore = true)
  public abstract Shareholding shareholderDtoToShareholder(ShareholderDto dto);


  public abstract ShareholdingStatsDto shareholdingStatsToShareholdingStatsDto(
      ShareholdingStats shareholdingStats);

  public abstract ShareholdingStats shareholdingStatsDtoToShareholdingStats(
          ShareholdingStatsDto dto);


  @Mapping(target = "startDate", source = "startDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "endDate", source = "endDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "name", source = "nameShortcut")
  @Mapping(target = "representing", source = "representingShortcut")
  @Mapping(target = "representingShortcut", ignore = true)
  @Mapping(target = "nameShortcut", ignore = true)
  @Mapping(target = "committeeMember", ignore = true)
  public abstract CommitteeMembershipDto committeMembershipToCommitteeMembershipDto(
      CommitteMembership member);


  @Mapping(target = "startDate", source = "startDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "endDate", source = "endDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "representingShortcut", source = "representing")
  @Mapping(target = "nameShortcut", source = "name")
  @Mapping(target = "committeeMember", ignore = true)
  public abstract CommitteMembership committeeMembershipDtoToCommitteMemberShip(
      CommitteeMembershipDto dto);


  @Mapping(target = "company", ignore = true)
  public abstract CommitteeMemberDto committeeMemberToCommitteeMemberDto(CommitteeMember member);

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "committeeMemberShipParam", source = "committeeMemberShipParam")
  public abstract void committeeMemberDtoToCommitteeMember(@MappingTarget CommitteeMember committeeMember, CommitteeMemberDto dto);

  public abstract CommitteeMember committeeMemberDtoToCommitteeMember(CommitteeMemberDto dto);

  @Mapping(target = "name",         source = "nameShortcut.name")
  @Mapping(target = "representing", source = "representingShortcut.name")
  @Mapping(target = "startDate",    source = "startDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "endDate",      source = "endDate",   qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "independant",  source = "independant")
  @Mapping(target = "type",         expression = "java(ms.getType() != null ? ms.getType().name() : null)")
  public abstract CommitteeMembershipModelDto committeMembershipToMembershipModelDto(CommitteMembership ms);

  public GovernanceViewModelDTO companyToGovernanceViewModelDto(Company company) {
    GovernanceViewModelDTO dto = new GovernanceViewModelDTO();

    List<CommitteeMembershipModelDto> board = new ArrayList<>();
    List<CommitteeMembershipModelDto> audit = new ArrayList<>();
    List<CommitteeMembershipModelDto> remuneration = new ArrayList<>();
    List<CommitteeMembershipModelDto> strategic = new ArrayList<>();

    if (company.getCommitteeMembers() != null) {
      for (CommitteeMember cm : company.getCommitteeMembers()) {
        for (CommitteMembership ms : cm.getCommitteMemberships()) {
          if (ms.getType() == null) continue;
          CommitteeMembershipModelDto mapped = committeMembershipToMembershipModelDto(ms);
          switch (ms.getType()) {
            case DIRECTOR     -> board.add(mapped);
            case AUDIT        -> audit.add(mapped);
            case REMUNERATION -> remuneration.add(mapped);
            case STRATEGIC    -> strategic.add(mapped);
          }
        }
      }
    }

    dto.setBoardOfDirectors(board);
    dto.setAuditCommitteeMembers(audit);
    dto.setRemunerationCommitteeMembers(remuneration);
    dto.setStrategicCommitteeMembers(strategic);

    // auditors is a single deprecated field, not a collection
    if (company.getAuditors() != null) {
      AfricinvestEntity auditor = company.getAuditors();
      String name = auditor.getSummary() != null ? auditor.getSummary().getName() : null;
      dto.setAuditors(name != null ? List.of(name) : List.of());
    } else {
      dto.setAuditors(List.of());
    }

    return dto;
  }
  @Mapping(target = "name",               source = "shortName")
  @Mapping(target = "shortName",          source = "shortName")
  @Mapping(target = "alias",              source = "alias")
  @Mapping(target = "website",            source = "website")
  @Mapping(target = "companyDescription", source = "description")
  @Mapping(target = "address",            source = "fullAddress.address")
  @Mapping(target = "country",            source = "fullAddress.country.genericName")
  @Mapping(target = "legalForm",          source = "legalForm.value")
  @Mapping(target = "financialESGSector", source = "financialESGSector.value")
  @Mapping(target = "sectors",            source = "sectorsParticipation", qualifiedByName = "sectorNames")
  @Mapping(target = "tags", source = "tags", qualifiedByName = "tagNames")
  @Mapping(target = "femaleLed",          source = "femaleLed")
  @Mapping(target = "youthLed",           source = "youthLed")
  public abstract OverviewCompanyProfileModelDTO companyToOverviewCompanyProfileModelDto(Company company);

  @Named("sectorNames")
  protected List<String> sectorNames(List<GICSParticipation> sectors) {
    if (sectors == null) return List.of();
    return sectors.stream()
            .filter(s -> s.getSector() != null)
            .map(s -> s.getSector().getGenericName())
            .toList();
  }

  @Named("tagNames")
  protected List<String> tagNames(Set<AfricinvestEntitySummary> tags) {
    if (tags == null) return List.of();
    return tags.stream()
            .map(AfricinvestEntitySummary::getName)
            .toList();
  }

  @Transactional
  @Mapping(target = "sector", source = "financialESGSector.value")
  @Mapping(target = "status", source = "dynamicCompanyStatus")
  @Mapping(target = "country", source = "fullAddress.country")
  @Mapping(target = "companyLogoId", source = "companyLogo.id")
  public abstract CompanyNameDto companyToCompanyNameDto(Company company);

    @Transactional
  public abstract CompanyGroupIndustryDto companyToCompanyGroupIndustryDto(Company company);


  @Mapping(target = "sector", source = "financialESGSector.value")
  public abstract CompanyNameDto taskFormCompanyFieldsToCompanyNameDto(
      TaskFormCompanyFields company);


  @Transactional
  public abstract List<CompanyNameDto> companyListToCompanyNameDtoList(List<Company> companies);


  @Mapping(target = "dynamicCompanyStatus", source = "status")
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "country", ignore = true)
  public abstract Company companyNameDtoToCompany(CompanyNameDto companyDto);


  public abstract List<Company> companyNameDtoListToCompanyList(
      List<CompanyNameDto> companyDtoList);


  @Mapping(target = "responsiblesNames", source = "esgActionPlan", qualifiedByName = "getResponsiblesNames")
  @Mapping(target = "plannedStartDate", source = "plannedStartDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "plannedCompletionDate", source = "plannedCompletionDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "reviewDate", source = "reviewDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "realEndDate", source = "realEndDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "realStartDate", source = "realStartDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "history", source = "history", qualifiedByName = "sortHistoriesByDate")
  public abstract ESGActionPlanDto esgActionPlanToESGActionPlanDto(ESGActionPlan esgActionPlan);

  @Mapping(target = "category",            source = "actionPlanCategory.value")
  @Mapping(target = "standardPerformance", source = "standardPerformance.value")
  @Mapping(target = "priority",            source = "severity.value")
  @Mapping(target = "correctiveAction",    source = "correctiveAction")
  @Mapping(target = "responsibleCategory", source = "responsibleCategory.value")
  @Mapping(target = "status",              source = "plannedCompletionDateState")
  @Mapping(target = "plannedStartDate",    source = "plannedStartDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "plannedEndDate",      source = "plannedCompletionDate", qualifiedByName = "convertDateToTimestamp")
  public abstract ESGActionPlanModelDTO esgActionPlanToESGActionPlanModelDto(ESGActionPlan esgActionPlan);

  public abstract List<ESGActionPlanModelDTO> esgActionPlansToESGActionPlanModelDtoList(List<ESGActionPlan> esgActionPlans);


  @Mapping(target = "plannedStartDate", source = "plannedStartDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "plannedCompletionDate", source = "plannedCompletionDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "reviewDate", source = "reviewDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "realEndDate", source = "realEndDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "realStartDate", source = "realStartDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "history", ignore = true)
  @Mapping(target = "responsibles", ignore = true)
  public abstract ESGActionPlan esgActionPlanDtoToESGActionPlan(ESGActionPlanDto dto);


  public abstract CoInvestorDto coInvestorToCoInvestorDto(CoInvestor coInvestor);

  @AfterMapping
  public void setCoInvestorName(@MappingTarget CoInvestorModelDTO dto, CoInvestor coInvestor) {
    if (coInvestor.getName() != null) {
      dto.setName(coInvestor.getName().toAfricinvestEntityDto().getName());
    }
  }


  public abstract CoInvestor coInvestorDtoToCoInvestor(CoInvestorDto dto);


  @Mapping(target = "startDate", source = "startDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "endDate", source = "endDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "company", ignore = true)
  @Mapping(target = "fund", ignore = true)
  @Transactional
  public abstract AlertDto alertToAlertDto(Alert alert);


  @Mapping(target = "startDate", source = "startDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "endDate", source = "endDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "company", ignore = true)
  @Mapping(target = "fund", ignore = true)
  @Mapping(target = "assignees", ignore = true)
  @Mapping(target = "relatedTo", ignore = true)
  public abstract Alert alertDtoToAlert(AlertDto dto);


  @Mapping(target = "invoiceDate", source = "invoiceDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "paymentDate", source = "paymentDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "distribution", source = "capitalCallAndDist")
  @Transactional
  @Named("receivableToReceivableDto")
  public abstract ReceivableDto receivableToReceivableDto(Receivable receivable);


  @Mapping(target = "invoiceDate", source = "invoiceDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "paymentDate", source = "paymentDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "company", ignore = true)
  @Mapping(target = "cashflow", ignore = true)
  public abstract Receivable receivableDtoToReceivable(ReceivableDto dto);


  public abstract AffiliateDto affiliateToAffiliateDto(Affiliate affiliate);


  @Mapping(target = "boardRepresentatives", ignore = true)
  public abstract Affiliate affiliateDtoToAffiliate(AffiliateDto dto);


  @Mapping(target = "description", source = "activity")
  @Mapping(target = "shareholdingPercentage", source = "hold")
  public abstract AffiliateCtkdDto affiliateToAffiliateCtkdDto(Affiliate affiliate);


  @Mapping(target = "activity", source = "description")
  @Mapping(target = "hold", source = "shareholdingPercentage")
  public abstract Affiliate affiliateCtkdDtoToAffiliateCtkd(AffiliateCtkdDto affiliateDto);


  @Mapping(target = "sectors", source = "sectorsParticipation")
  @Mapping(target = "currency", source = "financialsCurrency")
  public abstract CompanyFieldsValidationDto companyToCompanyFieldsValidation(Company company);


  @Mapping(target = "sectorsParticipation", source = "sectors")
  @Mapping(target = "financialsCurrency", source = "currency")
  @Mapping(target = "sectors", ignore = true)
  @Mapping(target = "id", ignore = true)
  public abstract Company companyFieldsValidationDtoToCompany(CompanyFieldsValidationDto dto,
      @MappingTarget Company company);


  public List<EventCalendarDto> fundToEventCalendarDto(Fund fund) {
    List<EventCalendarDto> dtos = new ArrayList<EventCalendarDto>();
    if (fund.getFirstClosingDate() != null) {
      EventCalendarDto dto = new EventCalendarDto();
      dto.setStart(fund.getFirstClosingDate());
      dto.setEnd(fund.getFirstClosingDate());
      dto.setTitle(fund.getShortName() + "_" + "FirstClosingDate");
      dto.setType(EventCalendarCategoryEnum.FUND_DATE);
      dtos.add(dto);
    }
    if (fund.getLastClosingDate() != null) {
      EventCalendarDto dto = new EventCalendarDto();
      dto.setStart(fund.getLastClosingDate());
      dto.setEnd(fund.getLastClosingDate());
      dto.setTitle(fund.getShortName() + "_" + "LastClosingDate");
      dto.setType(EventCalendarCategoryEnum.FUND_DATE);
      dtos.add(dto);
    }
    if (fund.getEndOfCommitmentPeriodDate() != null) {
      EventCalendarDto dto = new EventCalendarDto();
      dto.setStart(fund.getEndOfCommitmentPeriodDate());
      dto.setEnd(fund.getEndOfCommitmentPeriodDate());
      dto.setTitle(fund.getShortName() + "_" + "EndOfCommit.Period");
      dto.setType(EventCalendarCategoryEnum.FUND_DATE);
      dtos.add(dto);
    }
    if (fund.getEndOfFollowonPeriodDate() != null) {
      EventCalendarDto dto = new EventCalendarDto();
      dto.setStart(fund.getEndOfFollowonPeriodDate());
      dto.setEnd(fund.getEndOfFollowonPeriodDate());
      dto.setTitle(fund.getShortName() + "_" + "EndFollow-on.Period");
      dto.setType(EventCalendarCategoryEnum.FUND_DATE);
      dtos.add(dto);
    }
    if (fund.getFundTermDate() != null) {
      EventCalendarDto dto = new EventCalendarDto();
      dto.setStart(fund.getFundTermDate());
      dto.setEnd(fund.getFundTermDate());
      dto.setTitle(fund.getShortName() + "_" + "TermDate");
      dto.setType(EventCalendarCategoryEnum.FUND_DATE);
      dtos.add(dto);
    }
    return dtos;
  }


  public List<EventCalendarDto> alertToEventCalendarDto(Alert alert) {
    List<EventCalendarDto> dtos = new ArrayList<EventCalendarDto>();
    EventCalendarDto dtoStart = new EventCalendarDto();
    EventCalendarDto dtoEnd = new EventCalendarDto();
    StringBuilder startEventTitleSB = new StringBuilder();
    if (alert.getStartDate() != null) {
      dtoStart.setStart(alert.getStartDate());
    }
    if (alert.getStartDate() != null) {
      dtoStart.setEnd(alert.getStartDate());
    }

    if (alert.getType() != null) {
      startEventTitleSB.append(alert.getType().getValue() + "_");
    }
    if (!alert.getRelatedTo().isEmpty()) {
      startEventTitleSB.append((getAENames(alert.getRelatedTo())));
    }
    StringBuilder endEventTitleSB = new StringBuilder(startEventTitleSB);
    startEventTitleSB.append("StartDate");
    dtoStart.setTitle(startEventTitleSB.toString());
    dtoStart.setType(EventCalendarCategoryEnum.ALERT);
    dtos.add(dtoStart);
    if (alert.getEndDate() != null) {
      dtoEnd.setStart(alert.getEndDate());
    }
    if (alert.getEndDate() != null) {
      dtoEnd.setEnd(alert.getEndDate());
    }

    endEventTitleSB.append("EndDate");
    dtoEnd.setTitle(endEventTitleSB.toString());
    dtoEnd.setType(EventCalendarCategoryEnum.ALERT);
    dtos.add(dtoEnd);
    return dtos;
  }


  @Mapping(target = "start", source = "meetingDate")
  @Mapping(target = "end", source = "meetingDate")
  @Mapping(target = "title", source = "meeting", qualifiedByName = "getMeetingTitle")
  @Mapping(target = "type", constant = "AGM")
  public abstract EventCalendarDto meetingToEventCalendarDto(Meeting meeting);


  @Mapping(target = "start", source = "paymentDate")
  @Mapping(target = "end", source = "paymentDate")
  @Mapping(target = "title", source = "receivable", qualifiedByName = "getReceivableTitle")
  @Mapping(target = "type", constant = "RECEIVABLE")
  public abstract EventCalendarDto receivableToEventCalendarDto(Receivable receivable);


  @Mapping(target = "countriesOfOperations", source = "company", qualifiedByName = "getCompanyCountriesOfOperations")
  @Mapping(target = "sectors", source = "company", qualifiedByName = "getCompanySectors")
  @Mapping(target = "status", source = "dynamicCompanyStatus")
  @Mapping(target = "auditors", source = "auditors", qualifiedByName = "getAfricinvestEntityName")
  @Mapping(target = "shortname", source = "shortName")
  @Mapping(target = "country", source = "fullAddress.country")
  public abstract CompanyOverviewDto companyToCompanyOverviewDto(Company company);


  @Mapping(target = "currency", source = "financialsCurrency")
  @Mapping(target = "sectors", source = "sectorsParticipation")
  @Mapping(target = "country", source = "fullAddress.country")
  public abstract CompanyGridDto companyToCompanyGridDto(Company company);


  public abstract CompanyShortNameDto companyToCompanyShortNameDto(Company company);


  @Mapping(target = "committeeMemberDtos", source = "committeeMembers")
  public abstract GovernanceViewDto companyToGovernanceViewDto(Company company);


  @Mapping(target = "companyType", source = "type")
  @Mapping(target = "relatedInvestor", source = "investor")
  @Mapping(target = "companyOwners", source = "companyOwners", qualifiedByName = "aiUserToSimpleAIUserDto")
  @Mapping(target = "contacts", ignore = true)
  @Mapping(target = "tags", ignore = true)
  public abstract CompanySummaryDto companyToCompanySummaryDto(Company company);


  @Mapping(target = "companyOwners", ignore = true)
  @Mapping(target = "companyType", source = "type")
  @Mapping(target = "relatedInvestor", source = "investor")
  public abstract CompanySummaryGridDto companyToCompanySummaryGridDto(Company company);


  @Mapping(target = "companyOwners", ignore = true)
  @Mapping(target = "companyType", source = "type")
  @Mapping(target = "relatedInvestor", source = "investor")
  public abstract CompanySummaryGridDto companySummaryGridProjectionToCompanySummaryGridDto(
      CompanySummaryGridProjection companySummaryGridProjection);


  @Mapping(target = "id", ignore = true)
  @Mapping(target = "type", source = "companyType")
  @Mapping(target = "tags", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  protected abstract Company companySummaryDtoToCompanyLocal(@MappingTarget Company company,
      CompanySummaryDto dto);

  public Company companySummaryDtoToCompany(CompanySummaryDto dto) {
    Company company =
        dto.getId() != null ? companyRepository.findById(dto.getId()).orElse(null) : new Company();

    return companySummaryDtoToCompanyLocal(company, dto);
  }

  @Named("gicsParticipationDtoToGICSParticipationAndSave")
  protected GICSParticipation gicsParticipationDtoToGICSParticipationAndSave(
      GICSParticipationDto gicsParticipationDto) {
    return gicsParticipationRepository.save(
        gicsMapper.gicsParticipationDtoToGICSParticipation(gicsParticipationDto));
  }

  @Named("contactInfoDtoToContactInfoAndSave")
  protected ContactInfo contactInfoDtoToContactInfoAndSave(ContactInfoDto contactInfoDto) {
    return contactInfoRepository.save(
        contactInfoMapper.ContactInfoDtoToContactInfo(contactInfoDto));
  }


  @Named("getCompanyDealGrids")
  protected List<DealGridDto> getCompanyDealGrids(List<Deal> deals) {
    if (deals == null) {
      return new ArrayList<>();
    }
    List<DealGridDto> dealsDto = new ArrayList<>();
    for (Deal deal : deals) {
      if (deal.getInvestmentTypeParameter() != null
          && deal.getInvestmentTypeParameter().getInvestmentType() != null &&
          !deal.getInvestmentTypeParameter().getInvestmentType().equals(DealTypeEnum.FOLLOWONINV)) {
        dealsDto.add(dealCompanyMapper.dealToDealGridDto(deal));
      }
    }
    return dealsDto;
  }

  @Named("getCompanyDealNames")
  protected List<DealNameDto> getCompanyDealNames(List<Deal> deals) {
    if (deals == null) {
      return new ArrayList<>();
    }
    List<DealNameDto> dealsDto = new ArrayList<>();
    for (Deal deal : deals) {
      if (deal.getInvestmentTypeParameter() != null
          && deal.getInvestmentTypeParameter().getInvestmentType() != null &&
          !deal.getInvestmentTypeParameter().getInvestmentType().equals(DealTypeEnum.FOLLOWONINV)) {
        dealsDto.add(dealOverviewMapper.dealToDealNameDto(deal));
      }
    }
    return dealsDto;
  }

  @Named("getCompanyInfo")
  protected List<ContactInfoDto> getCompanyInfo(List<ContactInfo> infoList) {
    if (infoList == null) {
      return new ArrayList<>();
    }
    List<ContactInfoDto> contactInfoDtos = new ArrayList<ContactInfoDto>();
    for (ContactInfo info : infoList) {
      if (info.isExclusive() ? isVisibleForLoggedUser(ContactInfoEnum.PHONE) : true) {
        contactInfoDtos.add(contactInfoMapper.contactInfoToContactInfoDto(info));
      }
    }
    return contactInfoDtos;
  }

  @Named("getMetricConfiguration")
  protected MetricConfiguration getMetricConfiguration(Long id) {
    if (id == null) {
      return null;
    } else {
      return companyRepository.findById(id).get().getEntryMetricConfiguration();
    }
  }

  @Named("getResponsiblesNames")
  protected String getResponsiblesNames(ESGActionPlan esgActionPlan) {
    if (esgActionPlan.getResponsibleCategory() == null) {
      return null;
    }

    if (esgActionPlan.getResponsibleCategory().getValue().equals("Other")) {
      return esgActionPlan.getOtherResponsible();
    } else {
      return esgActionPlan.getResponsibleCategory().getValue();
    }

  }

  @Named("getMeetingTitle")
  protected String getMeetingTitle(Meeting meeting) {
    SimpleDateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    formatter.setTimeZone(TimeZone.getTimeZone("Africa/Tunis"));
    String dateAsString = "";
    if (meeting.getMeetingDate() != null) {
      dateAsString = formatter.format(meeting.getMeetingDate());
    }
    if (meeting.getCompany() != null) {
      return
          meeting.getType().getValue() + "_" + meeting.getCompany().getName() + "_"
              + dateAsString;
    } else {
      return null;
    }

  }

  @Named("getReceivableTitle")
  protected String getReceivableTitle(Receivable receivable) {
    String type = "";
    String currency = "";
    String amount = "";
    SimpleDateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    formatter.setTimeZone(TimeZone.getTimeZone("Africa/Tunis"));
    String dateAsString = "";
    if (receivable.getPaymentDate() != null) {
      dateAsString = formatter.format(receivable.getPaymentDate());
    }
    if (receivable.getType() != null) {
      type = receivable.getType().getValue() + "_";
    }
    if (receivable.getCurrency() != null) {
      if (receivable.getAmount() != null) {
        currency = "_" + receivable.getCurrency().getName();
      } else {

        currency = receivable.getCurrency().getName();
      }
    }

    if (receivable.getAmount() != null) {
      if (receivable.getCurrency() != null) {
        amount = "_" + String.valueOf(receivable.getAmount().intValue());

      } else {
        amount = String.valueOf(receivable.getAmount().intValue());
      }
    }
    amount = "_" + receivable.getAmount();
    if (receivable.getBeneficiary() != null) {
      return
          type + receivable.getBeneficiary().getSummary().getName() + "_" + receivable.getPayer().getSummary().getName() + "_"
              + dateAsString + " " + currency + " " + amount;
    } else {
      return null;
    }
  }

  @Named("getAfricinvestEntityName")
  protected String getAfricinvestEntityName(AfricinvestEntity africinvestEntity) {
    return africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(africinvestEntity) == null ? null
        : africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(africinvestEntity).getName();
  }

  @Named("getCompanyCountriesOfOperations")
  protected List<LocationDto> getCompanyCountriesOfOperations(Company company) {
    if (company.getCountriesOfOperations() == null) {
      return new ArrayList<>();
    }
    List<LocationDto> countriesOfOperations = new ArrayList<>();
    for (Location location : company.getCountriesOfOperations()) {
      LocationDto country = locationMapper.locationToLocationDto(location);
      if (country.getName() == null) {
        Location country1 = countryRepository.findById(country.getId()).orElse(null);
        if (country1 != null) {
          country.setName(country1.getGenericName());
        }
      }
      countriesOfOperations.add(country);
    }
    return countriesOfOperations;
  }

  @Named("sortHistoriesByDate")
  protected List<ESGActionPlanHistory> sortHistoriesByDate(
      List<ESGActionPlanHistory> esgActionPlanHistory) {
    Collections.sort(esgActionPlanHistory);
    Collections.reverse(esgActionPlanHistory);
    return esgActionPlanHistory;
  }

  @Named("getCompanySectors")
  public List<GICSDto> getCompanySectors(Company company) {
    if (company.getSectorsParticipation() == null) {
      return new ArrayList<>();
    }
    List<GICSDto> sectorsDto = new ArrayList<GICSDto>();
    for (GICSParticipation sector : company.getSectorsParticipation()) {
      sectorsDto.add(gicsMapper.gicsParticipationToGICSParticipationDto(sector).getSectorDto());
    }
    return sectorsDto;
  }

  @Transactional
  public boolean isVisibleForLoggedUser(ContactInfoEnum infoType) {
    boolean visible = true;
    AIUser currentUser = sessionBean.getUser();
    Operation operation = (infoType.equals(ContactInfoEnum.EMAIL))
        ? operationRepository.findByOperation(HIDE_EMAIL_OPERATION)
        : operationRepository.findByOperation(HIDE_PHONE_OPERATION);
    for (Role role : currentUser.getRoles()) {
      List<GrantedAuthority> operations = new ArrayList<GrantedAuthority>();
      operations.addAll(role.getOperations());
      Role currentRole = roleRepository.findById(role.getId()).orElse(null);
      if (operations.contains(operation) && visible == true) {
        visible = (infoType.equals(ContactInfoEnum.EMAIL))
            ? currentRole.getEmailBlacklist().contains(currentUser)
            : currentRole.getPhoneBlacklist().contains(currentUser);
      }
    }
    return visible;
  }

  protected String getAENames(Set<AfricinvestEntity> entities) {
    List<String> names = entities.stream()
        .map(ae -> ae.getSummary())
        .filter(summary -> summary != null)
        .map(summary -> summary.getName())
        .toList();

    return String.join(", ", names);
  }

  @Transactional
  public abstract List<CompanyDto> companyListToCompanyDtoList(List<Company> companies);

  public abstract List<Company> companyDtoListToCompanyList(
      List<CompanyDto> companyDtoList);

  public abstract Company dealCompanyViewToCompany(DealCompanyView companyView);

  public abstract CompanyModelDTO CompanyModelDTOToCompany(Company company);
  public abstract Company companyToCompanyModelDTO(CompanyModelDTO dto);

  // ══════════════════════════════════════════════════════════
  //  COMPANY AGENT MAPPINGS
  // ══════════════════════════════════════════════════════════

  @Mapping(target = "companyType",    expression = "java(company.getType() != null ? company.getType().getValue() : null)")
  @Mapping(target = "currency",       expression = "java(company.getCurrency() != null ? company.getCurrency().getName() : null)")
  @Mapping(target = "status",         expression = "java(company.getCompanyStatus() != null ? company.getCompanyStatus().name() : null)")
  @Mapping(target = "dynamicStatus",  expression = "java(company.getDynamicCompanyStatus() != null ? company.getDynamicCompanyStatus().name() : null)")
  @Mapping(target = "dateOfStartOfActivity", source = "dateOfStartOfActivity", qualifiedByName = "convertDateToString")
  @Mapping(target = "closingDate",    source = "closingDate",          qualifiedByName = "convertDateToString")
  @Mapping(target = "committeeMembers", source = "committeeMembers")
  @Mapping(target = "fullAddress",    source = "fullAddress")
  @Mapping(target = "companySector",  source = "companySector", qualifiedByName = "gicsListToSectorInfo")
  @Mapping(target = "companyOwners",  source = "companyOwners", qualifiedByName = "aiUserSetToOwnerList")
  public abstract CompanyAgentDto companyToCompanyAgentDto(Company company);

  public abstract CompanyAgentFinancialHighlights companyToFinancialHighlights(Company company);

  public abstract List<CompanyAgentDto> companiesToAgentDtoList(List<Company> companies);

  // Converter from CompanySummaryGridDto to CompanyAgentDto
  @Mapping(target = "companyType", expression = "java(gridDto.getCompanyType() != null ? gridDto.getCompanyType().getValue() : null)")
  @Mapping(target = "status", expression = "java(gridDto.getCategory() != null ? gridDto.getCategory().name() : null)")
  @Mapping(target = "companySector", ignore = true)
  @Mapping(target = "currency", ignore = true)
  @Mapping(target = "businessDescription", ignore = true)
  @Mapping(target = "description", ignore = true)
  @Mapping(target = "website", ignore = true)
  @Mapping(target = "dynamicStatus", ignore = true)
  @Mapping(target = "dateOfStartOfActivity", ignore = true)
  @Mapping(target = "closingDate", ignore = true)
  @Mapping(target = "numberOfEmployees", ignore = true)
  @Mapping(target = "committeeMembers", ignore = true)
  @Mapping(target = "fullAddress", ignore = true)
  @Mapping(target = "companyOwners", ignore = true)
  public abstract CompanyAgentDto companySummaryGridDtoToCompanyAgentDto(CompanySummaryGridDto gridDto);

  public abstract List<CompanyAgentDto> companySummaryGridDtoListToCompanyAgentDtoList(List<CompanySummaryGridDto> gridDtos);

  @Mapping(target = "name", expression = "java(aiUser.getFirstName() + \" \" + aiUser.getLastName())")
  public abstract CompanyAgentOwnerInfo aiUserToCompanyAgentOwnerInfo(AIUser aiUser);

  @Named("aiUserSetToOwnerList")
  public abstract List<CompanyAgentOwnerInfo> aiUserSetToCompanyAgentOwnerInfoList(Set<AIUser> aiUserSet);

  @Mapping(target = "name", source = "genericName")
  public abstract CompanyAgentSectorInfo gicsToCompanyAgentSectorInfo(GICS gics);

  @Named("gicsListToSectorInfo")
  public List<CompanyAgentSectorInfo> gicsListToCompanyAgentSectorInfoList(List<GICS> gicsList) {
    if (gicsList == null) return null;
    return gicsList.stream()
            .filter(gics -> gics instanceof Sector)
            .map(gics -> {
              Sector sector = (Sector) gics;
              return new CompanyAgentSectorInfo(sector.getName());
            })
            .collect(java.util.stream.Collectors.toList());
  }

  @Mapping(target = "name",               source = "shareholder.name")
  @Mapping(target = "holdPercentage",     source = "hold")
  @Mapping(target = "expectedPercentage", source = "expected")
  @Mapping(target = "type",               expression = "java(shareholding.getType() != null ? shareholding.getType().getValue() : null)")
  public abstract CompanyAgentShareholderInfo shareholdingToShareholderInfo(Shareholding shareholding);

  public abstract List<CompanyAgentShareholderInfo> shareholdingsToShareholderInfoList(Set<Shareholding> shareholdings);

  @Mapping(target = "street",  source = "address")
  // use the main name field for country; genericName is often null/empty
  @Mapping(target = "country", source = "country.genericName")
  public abstract CompanyAgentAddressInfo addressToAddressInfo(com.africinvest.erp.domain.crm.Address address);

  @Mapping(target = "memberType",   source = "committeeMemberShipParam.value")
  @Mapping(target = "memberships",  source = "committeMemberships")
  public abstract CompanyAgentCommitteeMemberInfo committeeMemberToInfo(CommitteeMember cm);

  public abstract List<CompanyAgentCommitteeMemberInfo> committeeMembersToInfoList(List<CommitteeMember> members);

  @Mapping(target = "name",        source = "nameShortcut.name")
  @Mapping(target = "representing", source = "representingShortcut.name")
  @Mapping(target = "type",        expression = "java(ms.getType() != null ? ms.getType().name() : null)")
  @Mapping(target = "startDate",   source = "startDate", qualifiedByName = "convertDateToString")
  @Mapping(target = "endDate",     source = "endDate",   qualifiedByName = "convertDateToString")
  @Mapping(target = "independent", source = "independant")
  public abstract CompanyAgentMembershipInfo committeMembershipToMembershipInfo(CommitteMembership ms);

  @Named("getAgentCompanySectors")
  protected String getAgentCompanySectors(Company company) {
    if (company.getCompanySector() == null || company.getCompanySector().isEmpty()) return null;
    return company.getCompanySector().stream()
        .map(gics -> gics.getGenericName())
        .collect(Collectors.joining(", "));
  }

  @Named("convertDateToString")
  protected String convertDateToString(java.util.Date date) {
    return date != null ? date.toString() : null;
  }

}
