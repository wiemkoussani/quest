package com.africinvest.erp.agentic.tool.investorTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.deal.RevisionModelDTO;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.fundRaising.FundRaisingModelDTO;
import com.africinvest.erp.agentic.model.investor.*;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.company.AlertFilter;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.KYCInvestor;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.InvestorFilterDto;
import com.africinvest.erp.dto.investor.InvestorMetrics;
import com.africinvest.erp.dto.relations.DynamicRelationDto;
import com.africinvest.erp.enumerations.EntityAuditEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.agentic.model.followUp.FollowUpModelDTO ;
import com.africinvest.erp.service.Company.IAlertService;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import com.africinvest.erp.service.Crm.IActivitySearchService;
import com.africinvest.erp.service.FollowUp.IFollowUpService;
import com.africinvest.erp.service.Fund.IFundRaisingService;
import com.africinvest.erp.service.Fund.IFundShareholdingService;
import com.africinvest.erp.service.Investor.IInvestorBankAccountService;
import com.africinvest.erp.service.Investor.IInvestorPortalService;
import com.africinvest.erp.service.Investor.IInvestorService;
import com.africinvest.erp.service.Investor.IInvestorVehicleService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.relations.IDynamicLinkService;
import com.africinvest.utils.audit.RevisionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.history.Revision;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Component
@Transactional(readOnly = true)
public class InvestorToolImpl implements InvestorTool {

    private final InvestorRepository       investorRepository;
    private final IFundShareholdingService fundShareholdingService;
    private final ShareholdingMapper       shareholdingMapper;
    private final DocumentMapper           documentMapper;
    private final IInvestorPortalService   investorPortalService;
    private final RevisionUtils            revisionUtils;
    private final InvestorMapper           mapper;
    private final IActivitySearchService   activitySearchService;
    private final IInvestorService         investorService;
    private final IParameterService        parameterService;
    private final InvestorSearchTool       investorSearchTool;
    private final IInvestorBankAccountService investorBankAccountService ;
    private final IFundRaisingService fundRaisingService ;
    private final IInvestorVehicleService investorVehicleService ;
    private final IFollowUpService followUpService ;
    private final IComplianceAlertService complianceAlertService ;
    private final AfricinvestEntityMapper africinvestEntityMapper ;
    private final IAlertService alertService ;
    private final IDynamicLinkService dynamicLinkService ;
    // ── MAIN ────────────────────────────── ───────────────────────────────────

    @Override
    public ExplainableModelResponse<List<InvestorMainModelDTO>> getInvestorMain(String investorName) {
        log.info("[MODEL TOOL] getInvestorMain called with investorName: '{}'", investorName);

        ExplainableModelResponse<List<InvestorMainModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        List<InvestorMainModelDTO> results = investors.stream()
                .map(mapper::investorToInvestorMainModelDTO)
                .filter(Objects::nonNull)
                .toList();

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investors fetched", results.size());
        return response;
    }

    // ── OVERVIEW ─────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, InvestorOverviewModelDTO>>> getInvestorOverview(String investorName) {
        log.info("[MODEL TOOL] getInvestorOverview called with investorName: '{}'", investorName);

        ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, InvestorOverviewModelDTO>>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        List<EntityResponseModelDTO<InvestorMainModelDTO, InvestorOverviewModelDTO>> results = new ArrayList<>();

        investors.forEach(investor -> {
            InvestorMainModelDTO main = mapper.investorToInvestorMainModelDTO(investor);

            Long investorId = investor.getId();
            Date cutOffDate = investorPortalService.getCutOffDate(investorId);
            if (cutOffDate == null) cutOffDate = new Date();

            InvestorOverviewModelDTO overview;
            try {
                InvestorMetrics metrics = investorPortalService.getInvestorMetrics(investorId);
                overview = mapper.investorMetricsToInvestorOverviewModelDTO(metrics);
            } catch (IllegalStatementException e) {
                log.warn("No metrics found for investor id '{}', returning empty overview", investorId);
                overview = new InvestorOverviewModelDTO();
            }

            overview.setCutOffDate(
                    cutOffDate.toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate().toString());

            results.add(new EntityResponseModelDTO<>(main, overview));
        });

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investor overviews fetched", results.size());
        return response;
    }

    // ── KYC ──────────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, InvestorKycModelDTO>>> getInvestorKyc(String investorName) {
        log.info("[MODEL TOOL] getInvestorKyc called with investorName: '{}'", investorName);

        ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, InvestorKycModelDTO>>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        List<EntityResponseModelDTO<InvestorMainModelDTO, InvestorKycModelDTO>> results = new ArrayList<>();

        investors.forEach(investor -> {
            InvestorMainModelDTO main = mapper.investorToInvestorMainModelDTO(investor);

            KYCInvestor kycInvestor = investor.getKycInvestor();
            if (kycInvestor == null) {
                results.add(new EntityResponseModelDTO<>(main, new InvestorKycModelDTO()));
                return;
            }

            InvestorKycModelDTO kycModel = mapper.kycInvestorToInvestorKycModelDTO(kycInvestor);
            kycModel.setKycRiskTypes(parameterService.getParametersByType(ParameterTypeEnum.KYC_RISK));

            Page<Revision> kycRevisionsPage = revisionUtils
                    .getRevisionsPageByEntity(kycInvestor.getId(), 1, 20, EntityAuditEnum.Kyc.name());

            kycModel.setKycRevisions(
                    kycRevisionsPage.getContent().stream()
                            .map(revision -> {
                                CustomRevisionEntity revEntity =
                                        (CustomRevisionEntity) revision.getMetadata().getDelegate();
                                RevisionModelDTO dto =
                                        mapper.customRevisionEntityToRevisionModelDTO(revEntity);
                                dto.setOperationType(revision.getMetadata().getRevisionType());
                                return dto;
                            })
                            .collect(Collectors.toList()));

            results.add(new EntityResponseModelDTO<>(main, kycModel));
        });

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investor KYC records fetched", results.size());
        return response;
    }

    // ── DOCUMENTS ────────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<DocumentModelDTO>>>> getInvestorDocuments(String investorName) {
        log.info("[MODEL TOOL] getInvestorDocuments called with investorName: '{}'", investorName);

        ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<DocumentModelDTO>>>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        List<EntityResponseModelDTO<InvestorMainModelDTO, List<DocumentModelDTO>>> results = new ArrayList<>();

        investors.forEach(investor -> {
            InvestorMainModelDTO main = mapper.investorToInvestorMainModelDTO(investor);

            List<DocumentModelDTO> documents = investor.getDocuments()
                    .stream()
                    .map(documentMapper::documentToDocumentModelDto)
                    .toList();

            results.add(new EntityResponseModelDTO<>(main, documents));
        });

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investor document sets fetched", results.size());
        return response;
    }

    // ── ALERTS ───────────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<AlertModelDTO>>>> getInvestorAlerts(String investorName) {
        log.info("[MODEL TOOL] getInvestorAlerts called with investorName: '{}'", investorName);

        ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<AlertModelDTO>>>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        List<EntityResponseModelDTO<InvestorMainModelDTO, List<AlertModelDTO>>> results = new ArrayList<>();

        investors.forEach(investor -> {
            InvestorMainModelDTO main = mapper.investorToInvestorMainModelDTO(investor);
            AlertFilter alertFilter = new AlertFilter();
            alertFilter.setRelatedTo(List.of(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(investor)));
            List<AlertModelDTO> reminders      = alertService.getAlertsPageModel(alertFilter);
            List<AlertModelDTO> complianceAlerts = complianceAlertService.getComplianceAlertPageModel(investor.getId());
            List<AlertModelDTO> alerts = new ArrayList<>();
            alerts.addAll(reminders);
            alerts.addAll(complianceAlerts);

            results.add(new EntityResponseModelDTO<>(main, alerts));
        });

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investor alert sets fetched", results.size());
        return response;
    }

    // ── FUND SUMMARY ─────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<FundShareholdingModelDTO>>>> getInvestorFundShareholdings(String investorName, String date) {
        log.info("[MODEL TOOL] getInvestorFundSummary called with investorName: '{}' and date: '{}'", investorName, date);

        ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<FundShareholdingModelDTO>>>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        Date valuationDate = parseDate(date);
        List<EntityResponseModelDTO<InvestorMainModelDTO, List<FundShareholdingModelDTO>>> results = new ArrayList<>();

        investors.forEach(investor -> {
            InvestorMainModelDTO main = mapper.investorToInvestorMainModelDTO(investor);

            List<FundShareholdingModelDTO> shareholdings = fundShareholdingService
                    .getFundShareholdingsByInvestorId(investor.getId(), valuationDate)
                    .getList()
                    .stream()
                    .map(shareholdingMapper::fundShareholdingDtoToFundShareholdingModelDto)
                    .toList();

            results.add(new EntityResponseModelDTO<>(main, shareholdings));
        });

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investor fund summaries fetched", results.size());
        return response;
    }

    // ── BANK ACCOUNTS ────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<BankAccountModelDTO>>>> getInvestorBankAccounts(String investorName) {
        log.info("[MODEL TOOL] getInvestorBankAccounts called with investorName: '{}'", investorName);

        ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<BankAccountModelDTO>>>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        List<EntityResponseModelDTO<InvestorMainModelDTO, List<BankAccountModelDTO>>> results = new ArrayList<>();

        investors.forEach(investor -> {
            InvestorMainModelDTO main = mapper.investorToInvestorMainModelDTO(investor);

            List<BankAccountModelDTO> bankAccounts = investorBankAccountService.getBankAccountByInvestorIdModel(investor.getId());
            results.add(new EntityResponseModelDTO<>(main, bankAccounts));
        });

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investor bank account sets fetched", results.size());
        return response;
    }

    // ── VEHICLES ─────────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<InvestorVehicleModelDTO>>>> getInvestorVehicles(String investorName) {
        log.info("[MODEL TOOL] getInvestorVehicles called with investorName: '{}'", investorName);

        ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<InvestorVehicleModelDTO>>>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        List<EntityResponseModelDTO<InvestorMainModelDTO, List<InvestorVehicleModelDTO>>> results = new ArrayList<>();

        investors.forEach(investor -> {
            InvestorMainModelDTO main = mapper.investorToInvestorMainModelDTO(investor);
            List<InvestorVehicleModelDTO> vehicles = investorVehicleService.getVehicleByInvestorIdModel(investor.getId());
            results.add(new EntityResponseModelDTO<>(main, vehicles));
        });

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investor vehicle sets fetched", results.size());
        return response;
    }

    // ── FUND RAISINGS ────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<FundRaisingModelDTO>>>> getFundRaisingsByInvestor(String investorName) {
        log.info("[MODEL TOOL] getFundRaisingsByInvestor called with investorName: '{}'", investorName);

        ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<FundRaisingModelDTO>>>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        List<EntityResponseModelDTO<InvestorMainModelDTO, List<FundRaisingModelDTO>>> results = new ArrayList<>();

        investors.forEach(investor -> {
            InvestorMainModelDTO main = mapper.investorToInvestorMainModelDTO(investor);
            List<FundRaisingModelDTO> fundRaisings = fundRaisingService.getFundRaisingPageModel(investor.getId());
            results.add(new EntityResponseModelDTO<>(main, fundRaisings));
        });

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investor fund raising sets fetched", results.size());
        return response;
    }

    // ── FUND CONTACTS ────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<ContactInvestorModelDTO>>>> getInvestorFundContacts(String investorName) {
        log.info("[MODEL TOOL] getInvestorFundContacts called with investorName: '{}'", investorName);

        ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<ContactInvestorModelDTO>>>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        List<EntityResponseModelDTO<InvestorMainModelDTO, List<ContactInvestorModelDTO>>> results = new ArrayList<>();

        investors.forEach(investor -> {
            InvestorMainModelDTO main = mapper.investorToInvestorMainModelDTO(investor);

            List<ContactInvestorModelDTO> contacts = investor.getFundContacts()
                    .stream()
                    .map(mapper::fundContactsToContactInvestorModelDTO)
                    .toList();

            results.add(new EntityResponseModelDTO<>(main, contacts));
        });

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investor fund contact sets fetched", results.size());
        return response;
    }

    // ── ACTIVITIES ───────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<ActivityInvestorModelDTO>>>> getActivitiesByInvestor(String investorName) {
        log.info("[MODEL TOOL] getActivitiesByInvestor called with investorName: '{}'", investorName);

        ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<ActivityInvestorModelDTO>>>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        List<EntityResponseModelDTO<InvestorMainModelDTO, List<ActivityInvestorModelDTO>>> results = new ArrayList<>();

        investors.forEach(investor -> {
            InvestorMainModelDTO main = mapper.investorToInvestorMainModelDTO(investor);

            List<ActivityInvestorModelDTO> activities = activitySearchService
                    .getInvestorActivitiesForModel(investor.getInvestorEntity().getId());

            results.add(new EntityResponseModelDTO<>(main, activities));
        });

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investor activity sets fetched", results.size());
        return response;
    }

    // ── FOLLOW UPS ───────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<FollowUpModelDTO>>>> getFollowUpsByInvestor(String investorName) {
        log.info("[MODEL TOOL] getFollowUpsByInvestor called with investorName: '{}'", investorName);

        ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<FollowUpModelDTO>>>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        List<EntityResponseModelDTO<InvestorMainModelDTO, List<FollowUpModelDTO>>> results = new ArrayList<>();

        investors.forEach(investor -> {
            InvestorMainModelDTO main = mapper.investorToInvestorMainModelDTO(investor);
            List<FollowUpModelDTO> followUps = followUpService.getFollowUpsForModel(investor.getId());
            results.add(new EntityResponseModelDTO<>(main, followUps));
        });

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investor follow-up sets fetched", results.size());
        return response;
    }

    // ── RELATIONS ────────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<DynamicRelationModelDTO>>>> getInvestorRelations(String investorName) {
        log.info("[MODEL TOOL] getInvestorRelations called with investorName: '{}'", investorName);

        ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<DynamicRelationModelDTO>>>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = investorSearchTool.resolveInvestorNames(response, List.of(investorName));
        if (matchedNames == null) return response;

        List<Investor> investors = investorService.getInvestorsForModel(matchedNames, new InvestorFilterDto());
        if (investors.isEmpty()) {
            response.noResults("No investors found for: " + investorName, null);
            return response;
        }

        List<EntityResponseModelDTO<InvestorMainModelDTO, List<DynamicRelationModelDTO>>> results = investors.stream()
                .map(investor -> {
                    InvestorMainModelDTO main   = mapper.investorToInvestorMainModelDTO(investor);
                    Long investorId             = investor.getId();
                    Long investorEntityId       = investor.getInvestorEntity().getId();

                    List<DynamicRelationModelDTO> relations =dynamicLinkService.findAllLinksBySummaryId(investor.getId())
                            .stream()
                            .map(mapper::dynamicRelationDtoToDynamicRelationModelDTO)
                            .toList();

                    return new EntityResponseModelDTO<>(main, relations);
                })
                .toList();

        response.success(results, "Found: " + results.size() + " investor(s).");
        log.debug("[MODEL TOOL] {} investor relation sets fetched", results.size());
        return response;
    }


    // ── PRIVATE HELPERS ──────────────────────────────────────────────────────

    private Date parseDate(String date) {
        if (date == null || date.isBlank()) {
            return new Date();
        }
        List<SimpleDateFormat> formats = List.of(
                new SimpleDateFormat("yyyy-MM-dd"),
                new SimpleDateFormat("dd/MM/yyyy"),
                new SimpleDateFormat("dd MMM yyyy"),
                new SimpleDateFormat("MM/dd/yyyy")
        );
        for (SimpleDateFormat fmt : formats) {
            try {
                fmt.setLenient(false);
                return fmt.parse(date);
            } catch (ParseException ignored) {}
        }
        log.warn("Could not parse date '{}', defaulting to today", date);
        return new Date();
    }

    private List<DynamicRelationModelDTO> extractRelations(
            ResponseEntity<ResultListWrapper<DynamicRelationDto>> serviceResponse) {

        if (serviceResponse == null
                || !serviceResponse.getStatusCode().is2xxSuccessful()
                || serviceResponse.getBody() == null
                || serviceResponse.getBody().getResults() == null) {
            return Collections.emptyList();
        }

        return mapper
                .dynamicRelationDtoListToDynamicRelationModelDTOList(
                        serviceResponse.getBody().getResults());
    }
}