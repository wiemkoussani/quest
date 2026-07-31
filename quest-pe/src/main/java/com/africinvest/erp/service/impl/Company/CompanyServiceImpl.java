package com.africinvest.erp.service.impl.Company;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.builder.AfricinvestEntitySummaryBuilder;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.GICSMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.company.Meeting;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.CompanyFilterDto;
import com.africinvest.erp.dto.LongStringPair;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.*;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.dashboard.DashboardCompanyDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.exception.custom.CompanyNameNotFoundException;
import com.africinvest.erp.exception.custom.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.committee.CommitteMembershipRepository;
import com.africinvest.erp.repository.committee.CommitteeMemberRepository;
import com.africinvest.erp.repository.committee.CommitteeTopicRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.ConflictedOutlookContactRepository;
import com.africinvest.erp.repository.commons.GICSParticipationRepository;
import com.africinvest.erp.repository.commons.TagRepository;
import com.africinvest.erp.repository.company.*;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.erp.repository.dashboard.ReportingFilterRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deliverable.CompanyMetricResponsibleRepository;
import com.africinvest.erp.repository.deliverable.TemplateRuleRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.esg.ESGActionPlanRepository;
import com.africinvest.erp.repository.esg.FicheESGRepository;
import com.africinvest.erp.repository.financialInstrument.InstrumentInfoRepository;
import com.africinvest.erp.repository.followUp.FollowUpRepository;
import com.africinvest.erp.repository.fund.ActionRepository;
import com.africinvest.erp.repository.impactData.ImpactDataRepository;
import com.africinvest.erp.repository.notice.DrawdownSubTypeRecordRepository;
import com.africinvest.erp.repository.notice.DrawdownSubTypeRepository;
import com.africinvest.erp.repository.relations.BidirectionalRelationRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.repository.shareholding.ShareholderRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingEventRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingRepository;
import com.africinvest.erp.repository.specification.CompanySpecification;
import com.africinvest.erp.repository.task.DeliverableTaskDispatchRepository;
import com.africinvest.erp.repository.task.DeliverableTaskInstanceRepository;
import com.africinvest.erp.repository.task.DeliverableTaskRequestRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import com.africinvest.erp.service.Deliverables.IMetricsAllocationRulesService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.edm.IEdmService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements ICompanyService {

    public static final int COMPANY_CLOSING_TIME_OFFSET = 12;
    private final TagRepository tagRepository;
    private final CompanyRepository companyRepository;
    private final GICSParticipationRepository gicsParticipationRepository;
    private final MeetingRepository meetingRepository;
    private final ActionRepository actionRepository;
    private final ActivityRepository activityRepository;
    private final CommitteMembershipRepository committeeMembershipRepository;
    private final CommitteeMemberRepository committeeMemberRepository;
    private final CommitteeTopicRepository committeeTopicRepository;
    private final CoInvestorRepository coInvestorRepository;
    private final AffiliateRepository affiliateRepository;
    private final AlertRepository alertRepository;
    private final DocumentRepository documentRepository;
    private final ImpactDataRepository impactDataRepository;
    private final CapTableRepository capTableRepository;
    private final CapitalizationRepository capitalizationRepository;
    private final FicheESGRepository ficheESGRepository;
    private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
    private final DealRepository dealRepository;
    @Lazy
    private final IAfricinvestEntityService africinvestEntityService;
    @Lazy
    private final IComplianceAlertService complianceAlertService;
    private final CompanyKeyDateRepository companyKeyDateRepository;
    private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository;
    private final SessionBean sessionBean;
    private final IRoleBasedAccessManagementService roleBasedAccessManagementService;
    private final IMetricsAllocationRulesService metricsAllocationRulesService;
    private final ISubmittedFormService submittedFormService;
    private final AddressRepository addressRepository;
    private final IEdmService edmService;
    private final CompanyMapper companyMapper;
    private final GICSMapper gICSMapper;
    private final DynamicLinkRepository dynamicLinkRepo;
    private final BidirectionalRelationRepository bidirectionalRelationRepository;
    private final IAccessRightsSpecificationService accessRightsSpecificationService;
    private final ParameterMapper parameterMapper;
    private final InstrumentInfoRepository instrumentInfoRepository;
    private final ESGActionPlanRepository esgActionPlanRepository;
    private final TemplateRuleRepository templateRuleRepository;
    private final DrawdownSubTypeRepository drawdownSubTypeRepository;
    private final DrawdownSubTypeRecordRepository drawdownSubTypeRecordRepository;
    private final ReportingFilterRepository reportingFilterRepository;
    private final ShareholdingRepository shareholdingRepository;
    private final DeliverableTaskRequestRepository deliverableTaskRequestRepository;
    private final DeliverableTaskDispatchRepository deliverableTaskDispatchRepository;
    private final DeliverableTaskInstanceRepository deliverableTaskInstanceRepository;
    private final ConflictedOutlookContactRepository conflictedOutlookContactRepository;
    private final ShareholderRepository shareholderRepository;
    private final ShareholdingEventRepository shareholdingEventRepository;
    private final FollowUpRepository followUpRepository;
    private final AIUserRepository aiUserRepository;
    private final CompanyMetricResponsibleRepository companyMetricResponsibleRepository;
    private final ExitOutlookRepository exitOutlookRepository;
    private final AlertEmailParamsRepository alertEmailParamsRepository;

    @Value("${application.client}")
    private String client;
    private List<String> searchFields = new ArrayList<>(Arrays.asList("name", "fullAddress.country.genericName", "shortName", "category"));

    @Override
    @Transactional
    public ResultListWrapper<DashboardCompanyDto> getDashboardCompany(int pageNumber, int itemPerPage, int param) {
        Specification<Company> specification = createCompanySpecification(new SpecificationConfig());
        Page<Company> companies = companyRepository.findAll(specification, PageRequest.of(pageNumber - 1, itemPerPage));
        List<DashboardCompanyDto> result = new ArrayList<>();
        for (Company company : companies) {
            DashboardCompanyDto dashboardCompany = new DashboardCompanyDto();
            dashboardCompany.setCompany(companyMapper.companyToCompanyNameDto(company));
            Collections.sort(company.getMeetings(),
                    (meeting1, meeting2) -> meeting1.getMeetingDate().getTime() > meeting2.getMeetingDate().getTime() ? -1 : 1);
            int to = Math.min(company.getMeetings().size(), param);
            List<Meeting> meetings = company.getMeetings().subList(0, to);
            for (Meeting meeting : meetings) {
                dashboardCompany.getMeetings().add(companyMapper.meetingToMeetingDto(meeting));
            }
            result.add(dashboardCompany);
        }
        Long count = companyRepository.countInPortfolioAndExitedAndPartiallyExitedPortfolioCompanies();
        return new ResultListWrapper<>(count, result);

    }

    @Transactional
    @Override
    public ResultListWrapper<CompanyGridDto> getCompanyPage(PageRequest page, SpecificationConfig specificationConfig) {
        specificationConfig.setSearchFields(searchFields);
        Specification<Company> specification = createCompanySpecification(specificationConfig);
        List<Company> companies = companyRepository.findAll(specification, page).getContent();
        List<CompanyGridDto> companiesDto = new ArrayList<>();

        for (Company company : companies) {
            companiesDto.add(companyMapper.companyToCompanyGridDto(company));
        }
        Long count = companyRepository.count(specification);

        return new ResultListWrapper<>(count, companiesDto);
    }

    private Specification<Company> createCompanySpecification(SpecificationConfig specificationConfig) {
        Specification<Company> baseSpecification = Specification.where(
                new EntitySpecification<>(getDashboardCompanySpecification(), specificationConfig)
        );
        Specification<Company> accessRightsSpecification = accessRightsSpecificationService.getCompaniesSpecification(
                PrivilegeLevelsConstants.LIST_ACCESS);
        return baseSpecification.and(accessRightsSpecification);
    }

    private CompanySpecification getDashboardCompanySpecification() {
        AIUser currentUser = sessionBean.getUser();
        List<CompanyDynamicStatusEnum> companyDynamicStatusEnums = new ArrayList<>();

        companyDynamicStatusEnums.add(CompanyDynamicStatusEnum.IN_PORTFOLIO);
        companyDynamicStatusEnums.add(CompanyDynamicStatusEnum.EXITED);
        return new CompanySpecification(currentUser, null, companyDynamicStatusEnums);
    }


    @Override
    @Transactional
    public CompanyDetailsDto saveCompany(CompanyDto companyDto) {
        Company companyToSave = companyMapper.companyDtoToCompany(companyDto);

        // Save Submitted Form :
        if (companyDto.getSubmittedForm() != null) {
            SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(companyDto.getSubmittedForm());
            companyToSave.setSubmittedForm(submittedForm);
        }

        FicheESG ficheESG = ficheESGRepository.save(new FicheESG());
        companyToSave.setFicheESG(ficheESG);
        companyToSave.setDynamicCompanyStatus(CompanyDynamicStatusEnum.NONE);
        Company company = companyRepository.save(companyToSave);

        // save CompanyKeyDates
        this.setCompanyKeyDates(company);

        // save Sectors
        Iterator<GICSParticipationDto> sectorParticipationIterator = companyDto.getSectors().iterator();
        GICSParticipation currentSectorParticipation;
        company.getSectorsParticipation().clear(); // if update
        company.getSectors().clear();
        while (sectorParticipationIterator.hasNext()) {
            currentSectorParticipation = gICSMapper.gicsParticipationDtoToGICSParticipation(sectorParticipationIterator.next());
            company.getSectorsParticipation().add(gicsParticipationRepository.save(currentSectorParticipation));
            company.getSectors().add(currentSectorParticipation.getSector());
        }
        company.getTags().clear();
        List<Tag> tags = new ArrayList<>();

        for (AfricinvestEntityDto tag : companyDto.getTags()) {
            if (tag.getId() == null) {
                tags.add(new Tag(tag.getName()));
            } else {
                tags.add(tagRepository.findById(tag.getId()).orElse(null));
            }

            Iterable<Tag> savedTags = tagRepository.saveAll(tags);
            Set<AfricinvestEntitySummary> tagSummaryList = new HashSet<>();
            AfricinvestEntitySummary tagSummary;
            for (Tag tg : savedTags) {
                tagSummary = new AfricinvestEntitySummary(tg.getId(), tg.getValue(), AfricinvestEntityEnumType.TAG, "TAG");
                tagSummary.setAfricinvestEntity(tg);
                tagSummaryList.add(tagSummary);
            }
            company.setTags(tagSummaryList);
            africinvestEntitySummaryRepository.saveAll(tagSummaryList);
        }
        Company savedCompany = companyRepository.save(company);
        AfricinvestEntitySummary companySummary = new AfricinvestEntitySummary(savedCompany.getId(), savedCompany.getShortName(),
                AfricinvestEntityEnumType.COMPANY, savedCompany.getDynamicCompanyStatus().toString());
        companySummary.setAfricinvestEntity(savedCompany);
        companySummary.setExtraDetails(new CompanyExtraDetails(savedCompany));
        AfricinvestEntitySummary africinvestEntitySummary = africinvestEntitySummaryRepository.save(companySummary);
        savedCompany.setSummary(africinvestEntitySummary);
        roleBasedAccessManagementService.generateAfricinvestEntityDynamicRoleBasedConfiguration(savedCompany);
        this.metricsAllocationRulesService.applyTemplateAllocationRules(company);
        return companyMapper.companyToCompanyDetailsDto(savedCompany);
    }

    private void setCompanyKeyDates(Company company) {
        // set company Identification Date or Year
        if (company.getIdentificationDate() != null || company.getIdentificationYear() != null) {
            List<CompanyKeyDate> keys = new ArrayList<>();
            CompanyKeyDateParameter companyKeyDateIdentificationParameter = companyKeyDateParameterRepository.findByActiveTrueAndValue(
                    "Year of identification");
            if (companyKeyDateIdentificationParameter != null) {
                CompanyKeyDate companyIdentificationKeyDate = new CompanyKeyDate();
                companyIdentificationKeyDate.setCompany(company);
                companyIdentificationKeyDate.setCompanyKeyParameter(companyKeyDateIdentificationParameter);
                if (company.getIdentificationDate() != null) {
                    companyIdentificationKeyDate.setDate(company.getIdentificationDate());
                } else {
                    Calendar calendar = Calendar.getInstance();
                    calendar.clear();
                    calendar.set(Calendar.YEAR, company.getIdentificationYear());
                    companyIdentificationKeyDate.setDate(calendar.getTime());
                }
                keys.add(companyIdentificationKeyDate);
                companyKeyDateRepository.save(companyIdentificationKeyDate);
                company.setCompanyKeyDates(keys);
            }
        }
    }

    @Override
    public CompanyDetailsDto getCompany(Long id, Integer revisionId) {
        Company company = findCompanyByEntityIdAndRevisionId(false, id, revisionId);
        return companyMapper.companyToCompanyDetailsDto(company);
    }

    @Override
    public CompanyNameDto getCompanyName(Long id) {
        return companyMapper.companyToCompanyNameDto(companyRepository.findById(id).orElse(null));
    }

    @Override
    public CompanyGroupIndustryDto getCompanyGroupIndustry(Long id) {
        return companyMapper.companyToCompanyGroupIndustryDto(companyRepository.findById(id).orElse(null));
    }


    @Override
    public void setCompanyKeyDate() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Map<String, Method> parameterValueToGetterMethod = new HashMap<String, Method>();
        parameterValueToGetterMethod.put(
                "Investment date", Company.class.getMethod("getInvestmentDate"));
        parameterValueToGetterMethod.put(
                "Incorporation date", Company.class.getMethod("getIncorporationDate"));
        parameterValueToGetterMethod.put("Year of start activity", Company.class.getMethod("getYearOfStartOfActivity"));
        parameterValueToGetterMethod.put(
                "Year of identification", Company.class.getMethod("getIdentificationYear"));

        Map<String, Boolean> yearDateTypeByParameterValue = new HashMap<String, Boolean>();
        yearDateTypeByParameterValue.put("Investment date", false);
        yearDateTypeByParameterValue.put("Incorporation date", false);
        yearDateTypeByParameterValue.put("Year of start activity", true);
        yearDateTypeByParameterValue.put(
                "Year of identification", true);
        List<Company> companiesToBeSaved = new ArrayList<Company>();
        for (Company company : companyRepository.findAll()) {
            System.out.print("-----Company id,name==>" + company.getId() + ", " + company.getName() + "/" + company.getShortName());
            List<CompanyKeyDate> companiesKey = new ArrayList<CompanyKeyDate>();
            for (CompanyKeyDateParameter companyKeyDateParameter : companyKeyDateParameterRepository.findAll()) {
                String value = companyKeyDateParameter.getValue();
                System.out.println("value==>" + value);
                CompanyKeyDate companyKeyDate = new CompanyKeyDate();
                companyKeyDate.setCompany(company);
                companyKeyDate.setCompanyKeyParameter(companyKeyDateParameter);
                if (yearDateTypeByParameterValue.get(value)) {
                    if (parameterValueToGetterMethod.get(value).invoke(company) != null) {
                        Calendar cld = Calendar.getInstance();
                        System.out.println("\n\n*******year===>" + parameterValueToGetterMethod.get(value).invoke(company));
                        cld.set(Calendar.YEAR, (Integer) parameterValueToGetterMethod.get(value).invoke(company));
                        companyKeyDate.setDate(cld.getTime());
                    }

                } else {
                    companyKeyDate.setDate((Date) parameterValueToGetterMethod.get(value).invoke(company));
                }
                companiesKey.add(companyKeyDate);
            }
            company.setCompanyKeyDates((List<CompanyKeyDate>) companyKeyDateRepository.saveAll(companiesKey));
            companiesToBeSaved.add(company);
        }
        companyRepository.saveAll(companiesToBeSaved);
        System.out.println(companiesToBeSaved);
    }

    @Override
    @Transactional
    public void remove(Long companyId) {

        // Retrieve the necessary ids
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new EntityNotFoundException("Company not found: " + companyId));

        Long summaryId = company.getSummary() != null ? company.getSummary().getId() : null;
        Long addressId = company.getFullAddress() != null ? company.getFullAddress().getId() : null;

        Long capitalizationId = capitalizationRepository
                .selectWhereEquals("id", Long.class, "company.id", companyId)
                .stream()
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);

        // cascade cleanup
        actionRepository.deleteWhereEquals("company.id", companyId);
        activityRepository.deleteWhereEquals("company.id", companyId);
        deleteCompanyAlerts(companyId);
        committeeMemberRepository.deleteWhereEquals("company.id", companyId);
        companyKeyDateRepository.deleteWhereEquals("company.id", companyId);
        impactDataRepository.deleteWhereEquals("company.id", companyId);
        meetingRepository.deleteWhereEquals("company.id", companyId);
        instrumentInfoRepository.deleteWhereEquals("company.id", companyId);
        esgActionPlanRepository.deleteWhereEquals("company.id", companyId);
        companyMetricResponsibleRepository.deleteWhereEquals("company.id", companyId);
        //  null/dissociate
        committeeTopicRepository.dissociateRelatedToByCompanyId(companyId);
        activityRepository.deleteRelatedTo(companyId);
        companyRepository.dissociateCompanyAuditors(companyId);
        companyRepository.dissociateCompanyParentGroup(companyId);
        edmService.dissociateDocumentRelatedToByAESId(companyId);
        //to be reviewed !!
        aiUserRepository.nullifyCompanyByCompanyId(companyId);

        documentRepository.nullifyWhereFkEquals("company", companyId);
        documentRepository.nullifyWhereFkEquals("affiliateCompany", companyId);
        documentRepository.nullifyWhereFkEquals("esgCompany", companyId);
        documentRepository.nullifyWhereFkEquals("shareholdingCompany", companyId);


        if (addressId != null) {
            companyRepository.detachFullAddress(companyId);
            addressRepository.deleteById(addressId);
        }

        if (capitalizationId != null) {
            deleteCapitalizationById(capitalizationId);
        }

        complianceAlertService.deleteComplianceAlert(companyId, AfricinvestEntityEnumType.COMPANY);
        templateRuleRepository.deleteTemplateRuleCompanyByCompanyId(companyId);
        deleteRelatedDrawDown(companyId);
        reportingFilterRepository.removeCompanyFromReportingFilter(companyId);
        deleteDeliverableTasks(companyId);

        deleteContactDynamicLinks(companyId);
        exitOutlookRepository.deleteExpectedExitsOutlookLinksByCompanyId(companyId);
        exitOutlookRepository.deleteCompanyExitOutlookByCompanyId(companyId);

        // Native join tables
        companyRepository.deleteCompanyOwnersByCompanyId(companyId);
        companyRepository.deleteCompaniesOperationCountriesParticipationByCompanyId(companyId);
        companyRepository.deleteCompaniesOperationCountriesByCompanyId(companyId);
        companyRepository.deleteCompaniesIndustryByCompanyId(companyId);
        companyRepository.deleteCompaniesSectorsByCompanyId(companyId);
        companyRepository.deleteCompaniesSectorsParticipationByCompanyId(companyId);
        companyRepository.deleteCompanySectorsByCompanyId(companyId);
        companyRepository.deleteCompaniesSubIndustryByCompanyId(companyId);
        companyRepository.deleteCompaniesSubIndustriesByCompanyId(companyId);
        companyRepository.deleteCompanyAuditorsByCompanyId(companyId);
        companyRepository.deleteCompanySpecificMetricMetaListByCompanyId(companyId);

        deleteCompanyAfricinvestEntityByIds(companyId, summaryId);
    }

    private void deleteCompanyAlerts(Long companyId) {
        List<Long> alertIds = alertRepository.selectWhereEquals("id", Long.class, "company.id", companyId);

        if (!alertIds.isEmpty()) {
            alertEmailParamsRepository.deleteWhereIn("alert.id", alertIds);
            alertRepository.deleteWhereIn("id", alertIds);
        }
    }
    private void deleteCompanyAfricinvestEntityByIds(Long companyId, Long summaryId) {
        conflictedOutlookContactRepository.deleteByAfricaInvestEntity(companyId);

        if (summaryId != null) {
            documentRepository.deleteRelatedToBySummaryId(summaryId);
            followUpRepository.deleteRelatedToBySummaryId(summaryId);
            africinvestEntitySummaryRepository.deleteByIdNative(summaryId);
        }
        companyRepository.deleteByIdNative(companyId);
    }


    private void deleteCapitalizationById(Long capitalizationId) {
        List<Long> capTableIds =
                capTableRepository.selectWhereEquals("id", Long.class, "capitalization.id", capitalizationId);

        if (!capTableIds.isEmpty()) {
            shareholderRepository.nullifyWhereFkIn("capTable", capTableIds);
            shareholdingEventRepository.nullifyWhereFkIn("capTable", capTableIds);
            capTableRepository.deleteWhereIn("id", capTableIds);
        }

        capitalizationRepository.deleteWhereEquals("id", capitalizationId);
    }

    public void deleteDeliverableTasks(Long companyId) {
        deliverableTaskInstanceRepository.deleteByCompanyValidator_Id(companyId);
        deliverableTaskInstanceRepository.dissociateTaskBySicarCompanyId(companyId);
        deliverableTaskRequestRepository.deleteIncludedCompaniesByCompanyId(companyId);
        List<Long> concernedDeliverableTaskDispatchIds = deliverableTaskDispatchRepository.findByCompanyValidatorId(companyId);
        deliverableTaskDispatchRepository.deleteCompaniesValidatorsByCompanyId(companyId);
        if (!concernedDeliverableTaskDispatchIds.isEmpty()) {
            List<Long> orphanedTaskDispatchIds = deliverableTaskDispatchRepository.findOrphanedTasks(concernedDeliverableTaskDispatchIds);
            if (!orphanedTaskDispatchIds.isEmpty()) {
                deliverableTaskDispatchRepository.deleteByIdIn(orphanedTaskDispatchIds);
            }
        }

    }

    public void deleteRelatedDrawDown(Long companyId) {
        List<Long> drawdownSubTypeIds =
                drawdownSubTypeRepository.selectWhereEquals("id", Long.class, "company.id", companyId);

        if (!drawdownSubTypeIds.isEmpty()) {
            drawdownSubTypeRecordRepository.deleteWhereIn("drawdownSubType.id", drawdownSubTypeIds);
            drawdownSubTypeRepository.deleteWhereIn("id", drawdownSubTypeIds);
        }
    }

    public void deleteContactDynamicLinks(Long companyId) {
        dynamicLinkRepo.deleteByCompany_IdOrEntitySummary_Id(companyId, companyId);
        bidirectionalRelationRepository.deleteAllByRelationOwner_IdOrOpposite_RelationOwner_Id(companyId, companyId);
    }

    @Override
    public ResultListWrapper<CompanyGridDto> getSuggestionsForMetricsMonitoring(CompanyFilterDto filter, PageRequest pageRequest) {
        ResultListWrapper<CompanyGridDto> companyList = companyRepository.findFilteredPage(filter, pageRequest);
        List<CompanyGridDto> grid = new ArrayList<>(companyList.getResults());
        grid.forEach(companyGridDto -> {
            List<LongStringPair> result = companyRepository.findAllJoinFetchSectorsByCompanyId(companyGridDto.getId());
            GICSParticipationDto gicsParticipationDto = new GICSParticipationDto();
            result.forEach(longStringPair -> {
                gicsParticipationDto.setId(null);
                GICSDto sectorDto = new GICSDto();
                sectorDto.setId(longStringPair.getALong());
                sectorDto.setName(longStringPair.getString());
                gicsParticipationDto.setSectorDto(sectorDto);
                companyGridDto.getSectors().add(gicsParticipationDto);
            });
        });

        return new ResultListWrapper<>(companyList.getCount(), grid);
    }

    public void createRelatedEntitiesFromCompany(Company company, CompanySummaryDto dto) {
        createAESummary(company);
    }

    private void createAESummary(Company company) {
        AfricinvestEntitySummary companySummary = new AfricinvestEntitySummaryBuilder().setId(company.getId())
                .setCategory(company.getCategory())
                .setName(company.getShortName())
                .setType(AfricinvestEntityEnumType.COMPANY).setSubType(
                        (company.getCategory().equals(AfricinvestEntityCategoryEnum.OTHER) ||
                                company.getCategory().equals(AfricinvestEntityCategoryEnum.INVESTOR)) ? company.getType().getValue()
                                : company.getDynamicCompanyStatus().toString())
                .setAfricinvestEntity(company)
                .createAfricinvestEntitySummary();
        companySummary.setExtraDetails(new CompanyExtraDetails(company));
        africinvestEntitySummaryRepository.save(companySummary);
    }


    @Override
    public List<CompanyShortNameDto> findCompaniesByCategory() {
        List<CompanyShortNameDto> companyShortNameList = companyRepository.findCompanyShortNameDtoByCategory(
                AfricinvestEntityCategoryEnum.DEAL);
        return companyShortNameList.stream().filter(companyShortNameDto -> companyShortNameDto.getDynamicCompanyStatus() != null).toList();
    }

    @Override
    public Company findCompanyByEntityIdAndRevisionId(Boolean throughDeal, Long entityId, Integer revisionId) {
        if (revisionId == null) {
            return extractCompany(throughDeal, entityId);
        } else {
            return extractCompanyAtSpecificRevision(throughDeal, entityId, revisionId);
        }
    }

    private Company extractCompany(Boolean fromDeal, Long entityId) {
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

    private Company extractCompanyAtSpecificRevision(Boolean fromDeal, Long entityId, Integer revisionId) {
        if (fromDeal) {
            Deal deal = dealRepository.findRevision(entityId, revisionId).get().getEntity();
            if (deal != null) {
                return deal.getCompany();
            } else {
                throw new DealNotFoundException("Deal could not be null");
            }
        } else {
            return companyRepository.findCompanyAtSpecificRevision(entityId, revisionId);
        }
    }

    public CompanyClosingDateDto saveCompanyClosingDate(Long companyId, CompanyClosingDateDto companyClosingDateDto) {
        CompanyClosingDateDto result = new CompanyClosingDateDto();
        if (companyClosingDateDto != null) {
            Company company = companyRepository.findById(companyId).orElse(null);
            if (company != null) {
                if (companyClosingDateDto.getClosingDate() != null) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(companyClosingDateDto.getClosingDate());
                    calendar.add(Calendar.HOUR_OF_DAY, COMPANY_CLOSING_TIME_OFFSET);
                    company.setClosingDate(calendar.getTime());
                }
                company.setClosingDateDisabled(companyClosingDateDto.getClosingDateDisabled());
                companyRepository.save(company);
                result.setClosingDate(company.getClosingDate());
                result.setClosingDateDisabled(company.getClosingDateDisabled());
            }
        }
        return result;
    }

    @Override
    public Company extractCompany(boolean fromDeal, Long entityId) {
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


    @Override
    public ParameterDto getCompanyType(Long id) {
        Company company = companyRepository.findById(id).orElse(null);
        if (company == null) {
            throw new CompanyNotFoundException("Company could not be null");
        }
        return parameterMapper.parameterToParameterDto(company.getType());
    }

    @Override
    public List<CompanyNameDto> getCompanyByName(String name) {
        List<Company> companies = companyRepository.findByNameLike(name);

        if (companies.isEmpty()) {
            throw new CompanyNameNotFoundException("Company with name '" + name + "' not found");
        }
        return companies.stream()
                .map(companyMapper::companyToCompanyNameDto)
                .collect(Collectors.toList());
    }


    private List<Company> getAuthorizedCompaniesByName(String companyName) {
        Specification<Company> spec = (root, query, builder) ->
                builder.and(
                        builder.like(builder.lower(root.get("name")), "%" + companyName.toLowerCase() + "%"),
                        accessRightsSpecificationService.getCompaniesSpecification(PrivilegeLevelsConstants.LIST_ACCESS).toPredicate(root, query, builder)
                );

        return companyRepository.findAll(spec);

    }

    @Override
    public List<String> getAllCompanySectors() {
        return companyRepository.findAllJoinFetchSectors()
                .stream()
                .map(pair -> pair.getString())
                .filter(name -> name != null && !name.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyAgentDto getCompanyAgentDetails(String companyName) {
        Company company = getAuthorizedCompaniesByName(companyName).stream().findFirst().orElse(null);
        if (company == null) {
            return null;
        }

        return companyMapper.companyToCompanyAgentDto(company);
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyAgentFinancialHighlights getCompanyAgentFinancials(String companyName) {
        Company company = getAuthorizedCompaniesByName(companyName).stream().findFirst().orElse(null);
        if (company == null) {
            return null;
        }
        return companyMapper.companyToFinancialHighlights(company);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllCompanyNamesForModel() {
        return getCompaniesForModel()
                .stream()
                .map(Company::getName)
                .filter(name -> name != null && !name.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    private List<Company> getCompaniesForModel() {
        Specification<Company> specification = buildCompanySpecificationForModel();
        try {
            return companyRepository.findAll(specification).stream().toList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to execute company query using specifications.", e);
        }
    }

    private Specification<Company> buildCompanySpecificationForModel() {
        AIUser currentUser = sessionBean.getUser();
        SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC");

        CompanySpecification companySpecification = new CompanySpecification(
                currentUser,
                null,           // category — null means all
                new ArrayList<>(),  // countries
                new ArrayList<>(),  // offices
                new ArrayList<>(),  // linkedTo
                new ArrayList<>(),  // typeList
                null                // type
        );

        return Specification.where(
                        new EntitySpecification<>(companySpecification, specificationConfig))
                .and(accessRightsSpecificationService.getCompaniesSpecification(
                        PrivilegeLevelsConstants.LIST_ACCESS));
    }

}
