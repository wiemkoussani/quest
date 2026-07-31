package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.committee.CommitteeFollowUp;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Capitalization;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.Meeting;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fees.Fees;
import com.africinvest.erp.domain.followUp.FollowUp;
import com.africinvest.erp.domain.forum.Post;
import com.africinvest.erp.domain.fund.*;
import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.investor.KYCInvestor;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.shareholding.Shareholding;
import com.africinvest.erp.domain.workflow.ProcessArtifactInstanceVersion;
import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedArtifact;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedStep;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.ProcessInstanceArtifactStateEnum;
import com.africinvest.erp.repository.specification.DealSpecification;
import com.africinvest.erp.repository.specification.InPortfolioDealSpecification;
import com.africinvest.utils.constants.DocumentSections;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.springframework.data.jpa.domain.Specification;

public class AccessRightsDocumentSpecification implements Specification<Document> {

  DealSpecification dealSpecification;
  InPortfolioDealSpecification inPortfolioDealSpecification;
  AccessRightsDealSpecification accessRightsDealSpecification;
  AccessRightsFundSpecification accessRightsFundSpecification;
  AccessRightsCompanySpecification accessRightsCompanySpecification;
  AccessRightsContactSpecification accessRightsContactDocumentSpecification;
  AccessRightsInvestorSpecification accessRightsInvestorSpecification;
  AccessRightsInvestorVehicleSpecification accessRightsInvestorVehicleSpecification;
  String originalDocumentSourceModule;
  String originalDocumentSourceSection;
  List<Long> docIdsRelatedToDynamicSection = new ArrayList<>();
  List<Long> docIdsRelatedToChecklists = new ArrayList<>();
  AccessRightsActivitySpecification accessRightsActivitySpecification;
  boolean isCrossModulesSection;
  EntityManager entityManager;
  AccessRightsCommitteeMeetingSpecification accessRightsCommitteeMeetingSpecification;

  public AccessRightsDocumentSpecification(DealSpecification dealSpecification, InPortfolioDealSpecification inPortfolioDealSpecification,
      AccessRightsDealSpecification accessRightsDealSpecification, AccessRightsFundSpecification accessRightsFundSpecification,
      AccessRightsCompanySpecification accessRightsCompanySpecification,
      AccessRightsContactSpecification accessRightsContactDocumentSpecification,
      AccessRightsInvestorSpecification accessRightsInvestorSpecification,
      AccessRightsInvestorVehicleSpecification accessRightsInvestorVehicleSpecification, String originalDocumentSourceModule,
      String originalDocumentSourceSection, List<Long> docIdsRelatedToDynamicSection, List<Long> docIdsRelatedToChecklists,
      AccessRightsActivitySpecification accessRightsActivitySpecification, boolean isCrossModulesSection, EntityManager entityManager,
      AccessRightsCommitteeMeetingSpecification accessRightsCommitteeMeetingSpecification) {
    this.dealSpecification = dealSpecification;
    this.inPortfolioDealSpecification = inPortfolioDealSpecification;
    this.accessRightsDealSpecification = accessRightsDealSpecification;
    this.accessRightsFundSpecification = accessRightsFundSpecification;
    this.accessRightsCompanySpecification = accessRightsCompanySpecification;
    this.accessRightsContactDocumentSpecification = accessRightsContactDocumentSpecification;
    this.accessRightsInvestorSpecification = accessRightsInvestorSpecification;
    this.accessRightsInvestorVehicleSpecification = accessRightsInvestorVehicleSpecification;
    this.originalDocumentSourceModule = originalDocumentSourceModule;
    this.originalDocumentSourceSection = originalDocumentSourceSection;
    this.docIdsRelatedToDynamicSection = docIdsRelatedToDynamicSection;
    this.docIdsRelatedToChecklists = docIdsRelatedToChecklists;
    this.accessRightsActivitySpecification = accessRightsActivitySpecification;
    this.isCrossModulesSection = isCrossModulesSection;
    this.entityManager = entityManager;
    this.accessRightsCommitteeMeetingSpecification = accessRightsCommitteeMeetingSpecification;
  }

  @Override
  public Predicate toPredicate(Root<Document> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  private Predicate toCustomPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();

    handleDealPredicates(root, query, builder, predicateList);

    handleFundPredicates(root, query, builder, predicateList);

    handleCompanyPredicates(root, query, builder, predicateList);

    handleContactPredicates(root, query, builder, predicateList);

    if (!docIdsRelatedToDynamicSection.isEmpty()) {
      Predicate dynamicSectionPredicate = root.get("id").in(docIdsRelatedToDynamicSection);
      predicateList.add(dynamicSectionPredicate);
    }
    if (!docIdsRelatedToChecklists.isEmpty()) {
      Predicate dynamicSectionPredicate = root.get("id").in(docIdsRelatedToChecklists);
      predicateList.add(dynamicSectionPredicate);
    }
    handleInvestorPredicates(root, query, builder, predicateList);

    handleVehiclePredicates(root, query, builder, predicateList);

    handleSPVPredicate(root, query, builder, predicateList);

    handleCommitteePredicates(root, query, builder, predicateList);

    return builder.or(predicateList.toArray(new Predicate[0]));
  }


  private Predicate createDealDocumentsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Predicate predicate1 = root.get("deal").get("id").in(dealSubquery);
    Subquery<Long> validatedVersionsSubquery = query.subquery(Long.class);
    Root<ProcessInstance> processInstanceRoot = validatedVersionsSubquery.from(ProcessInstance.class);

    Join<ProcessInstance, ProcessInstanceReachedStep> stepJoin = processInstanceRoot.join("processInstanceReachedSteps", JoinType.LEFT);
    Join<ProcessInstanceReachedStep, ProcessInstanceReachedArtifact> artifactJoin = stepJoin.join("processInstanceReachedArtifacts",
        JoinType.LEFT);
    Join<ProcessInstanceReachedArtifact, ProcessArtifactInstanceVersion> versionJoin = artifactJoin.join("validatedVersions",
        JoinType.LEFT);
    Join<ProcessArtifactInstanceVersion, Document> documentJoin = versionJoin.join("documentList", JoinType.LEFT);

    validatedVersionsSubquery.select(documentJoin.get("id"));

    Predicate dealCondition = builder.or(
        processInstanceRoot.get("deal").get("id").in(dealSubquery),
        processInstanceRoot.join("coInvDeals", JoinType.LEFT).get("id").in(dealSubquery)
    );

    Predicate validationConditions = builder.and(
        builder.isNotEmpty(artifactJoin.get("validatedVersions")),
        builder.equal(artifactJoin.get("state"), ProcessInstanceArtifactStateEnum.VALIDATED)
    );

    Subquery<Long> maxVersionIdSubquery = query.subquery(Long.class);
    Root<ProcessInstance> maxProcessInstanceRoot = maxVersionIdSubquery.from(ProcessInstance.class);
    Join<ProcessInstance, ProcessInstanceReachedStep> maxStepJoin = maxProcessInstanceRoot.join("processInstanceReachedSteps",
        JoinType.LEFT);
    Join<ProcessInstanceReachedStep, ProcessInstanceReachedArtifact> maxArtifactJoin = maxStepJoin.join("processInstanceReachedArtifacts",
        JoinType.LEFT);
    Join<ProcessInstanceReachedArtifact, ProcessArtifactInstanceVersion> maxVersionJoin = maxArtifactJoin.join("validatedVersions",
        JoinType.LEFT);

    maxVersionIdSubquery.select(builder.max(maxVersionJoin.get("id")))
        .where(builder.and(
            builder.equal(maxArtifactJoin.get("id"), artifactJoin.get("id")),
            builder.isNotEmpty(maxArtifactJoin.get("validatedVersions")),
            builder.equal(maxArtifactJoin.get("state"), ProcessInstanceArtifactStateEnum.VALIDATED)
        ));

    Predicate latestVersionCondition = versionJoin.get("id").in(maxVersionIdSubquery);

    validatedVersionsSubquery.where(builder.and(dealCondition, validationConditions, latestVersionCondition));

    Predicate predicate2 = root.get("id").in(validatedVersionsSubquery);
    return builder.or(predicate1, predicate2);
  }

  private Predicate createDealActivitiesAndMeetingsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Predicate meetingPredicate = this.createDealMeetingDocsPredicate(root, query, dealSubquery);
    Predicate activitiesPredicate = this.createDealActivitiesRelatedToMeetingAndActivitiesPredicate(root, query, dealSubquery);
    return builder.or(meetingPredicate, activitiesPredicate);
  }

  private Predicate createDealFeesDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Subquery<Long> feesSubquery = query.subquery(Long.class);
    Root<Fees> feesRoot = feesSubquery.from(Fees.class);
    feesSubquery.select(feesRoot.get("id"))
        .where(feesRoot.get("deal").get("id").in(dealSubquery));

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Fees> feesRootForDocs = documentSubquery.from(Fees.class);
    Join<Fees, Document> documentsJoin = feesRootForDocs.join("documents");

    documentSubquery.select(documentsJoin.get("id"))
        .where(feesRootForDocs.get("id").in(feesSubquery));

    return root.get("id").in(documentSubquery);
  }

  private Predicate createDealFinancialsDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<MetricTemplateInstance> mtiRoot = documentSubquery.from(MetricTemplateInstance.class);
    Join<MetricTemplateInstance, Document> mtiDocumentJoin = mtiRoot.join("document", JoinType.INNER);
    Join<MetricTemplateInstance, Company> mtiCompanyJoin = mtiRoot.join("company", JoinType.INNER);
    Join<Company, Deal> companyDealJoin = mtiCompanyJoin.join("deals", JoinType.INNER);
    documentSubquery.select(mtiDocumentJoin.get("id"))
        .where(builder.in(companyDealJoin.get("id")).value(dealSubquery));
    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createDealShareholderAndGovernanceDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Predicate dealShareholdeingDocsPredicate = this.createDealShareholdeingDocsPredicate(root, query, builder, dealSubquery);
    Predicate dealAffiliatesDocsPredicate = this.createDealAffiliatesDocsPredicate(root, query, builder, dealSubquery);
    Predicate dealShareholdeingDocumentsHistoryDocsPredicate = this.createDealShareholdeingDocumentsHistoryDocsPredicate(root, query,
        builder, dealSubquery);
    Predicate dealCaptDocumentsDocsPredicate = this.createDealCaptDocumentsDocsPredicate(root, query, builder, dealSubquery);
    Predicate predicate = builder.or(dealShareholdeingDocsPredicate, dealAffiliatesDocsPredicate);
    Predicate predicate2 = builder.or(dealShareholdeingDocumentsHistoryDocsPredicate, dealCaptDocumentsDocsPredicate);
    return builder.or(predicate, predicate2);
  }

  private Predicate createDealShareholdeingDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Shareholding> mtiRoot = documentSubquery.from(Shareholding.class);
    Join<Shareholding, Document> mtiDocumentJoin = mtiRoot.join("documents", JoinType.INNER);
    Join<Shareholding, Company> mtiCompanyJoin = mtiRoot.join("company", JoinType.INNER);
    Join<Company, Deal> companyDealJoin = mtiCompanyJoin.join("deals", JoinType.INNER);
    documentSubquery.select(mtiDocumentJoin.get("id"))
        .where(builder.in(companyDealJoin.get("id")).value(dealSubquery));
    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createDealAffiliatesDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Company> cRoot = documentSubquery.from(Company.class);
    Join<Company, Document> mtiDocumentJoin = cRoot.join("affiliateDocuments", JoinType.INNER);
    Join<Company, Deal> companyDealJoin = cRoot.join("deals", JoinType.INNER);
    documentSubquery.select(mtiDocumentJoin.get("id"))
        .where(builder.in(companyDealJoin.get("id")).value(dealSubquery));

    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createDealCaptDocumentsDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);

    Root<Capitalization> mtiRoot = documentSubquery.from(Capitalization.class);
    Join<Capitalization, Document> mtiDocumentJoin = mtiRoot.join("documents", JoinType.INNER);

    Join<Capitalization, Company> mtiCompanyJoin = mtiRoot.join("company", JoinType.INNER);
    Join<Company, Deal> companyDealJoin = mtiCompanyJoin.join("deals", JoinType.INNER);

    documentSubquery.select(mtiDocumentJoin.get("id"))
        .where(builder.in(companyDealJoin.get("id")).value(dealSubquery));
    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createDealShareholdeingDocumentsHistoryDocsPredicate(Root<Document> root, AbstractQuery<?> query,
      CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Company> companyRoot = documentSubquery.from(Company.class);
    Join<Company, Document> companyDocumentJoin = companyRoot.join("shareholdingDocuments", JoinType.INNER);
    Join<Company, Deal> companyDealJoin = companyRoot.join("deals", JoinType.INNER);
    documentSubquery.select(companyDocumentJoin.get("id"))
        .where(builder.in(companyDealJoin.get("id")).value(dealSubquery));
    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createDealFollowDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Subquery<Long> companySubquery = query.subquery(Long.class);
    Root<Deal> dealRoot = companySubquery.from(Deal.class);
    companySubquery.select(dealRoot.get("company").get("id"))
        .where(dealRoot.get("id").in(dealSubquery));

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<FollowUp> followUpRoot = documentSubquery.from(FollowUp.class);
    Join<FollowUp, Document> documentsJoin = followUpRoot.join("documents");
    Join<FollowUp, AfricinvestEntitySummary> relatedToJoin = followUpRoot.join("relatedTo");
    Predicate followUpPredicate = relatedToJoin.get("id").in(companySubquery);
    documentSubquery.select(documentsJoin.get("id")).where(followUpPredicate);
    return root.get("id").in(documentSubquery);
  }

  private Predicate createDealMetricssDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<MetricTemplateInstance> mtiRoot = documentSubquery.from(MetricTemplateInstance.class);
    Join<MetricTemplateInstance, Document> mtiDocumentJoin = mtiRoot.join("document", JoinType.INNER);
    Join<MetricTemplateInstance, Company> mtiCompanyJoin = mtiRoot.join("company", JoinType.INNER);
    Join<Company, Deal> companyDealJoin = mtiCompanyJoin.join("deals", JoinType.INNER);
    documentSubquery.select(mtiDocumentJoin.get("id"))
        .where(builder.in(companyDealJoin.get("id")).value(dealSubquery));
    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createDealForumDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Post> postRoot = documentSubquery.from(Post.class);
    Join<Post, Document> postDocumentJoin = postRoot.join("document", JoinType.INNER);
    Join<Post, Deal> postDealJoin = postRoot.join("deal", JoinType.INNER);
    documentSubquery.select(postDocumentJoin.get("id"))
        .where(builder.in(postDealJoin.get("id")).value(dealSubquery));
    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createDealImpactDataDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<MetricTemplateInstance> mtiRoot = documentSubquery.from(MetricTemplateInstance.class);
    Join<MetricTemplateInstance, Document> mtiDocumentJoin = mtiRoot.join("document", JoinType.INNER);
    Join<MetricTemplateInstance, Company> mtiCompanyJoin = mtiRoot.join("company", JoinType.INNER);
    Join<Company, Deal> companyDealJoin = mtiCompanyJoin.join("deals", JoinType.INNER);
    documentSubquery.select(mtiDocumentJoin.get("id"))
        .where(builder.in(companyDealJoin.get("id")).value(dealSubquery));
    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createDealEsgDocumentsDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Company> companyRoot = documentSubquery.from(Company.class);
    Join<Company, Document> docCompanyJoin = companyRoot.join("esgDocuments", JoinType.INNER);
    Join<Company, Deal> companyDealJoin = companyRoot.join("deals", JoinType.INNER);

    documentSubquery.select(docCompanyJoin.get("id"))
        .where(builder.in(companyDealJoin.get("id")).value(dealSubquery));

    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createDealValuationsDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    Subquery<FundCashflow> fcSubquery = query.subquery(FundCashflow.class);
    Root<FundCashflow> fcRoot = fcSubquery.from(FundCashflow.class);
    Join<FundCashflow, Document> fcWorkingsJoin = fcRoot.join("workings", JoinType.INNER);
    Join<FundCashflow, Company> fcCompanyJoin = fcRoot.join("company", JoinType.INNER);
    Join<FundCashflow, Fund> fcFundJoin = fcRoot.join("fund", JoinType.INNER);

    Subquery<Deal> dealExistsSubquery = fcSubquery.subquery(Deal.class);
    Root<Deal> dealRoot = dealExistsSubquery.from(Deal.class);
    Join<Deal, InvestmentEntity> dealFirstInvJoin = dealRoot.join("firstInvestment", JoinType.LEFT);
    Join<Deal, InvestmentEntity> dealSecondInvJoin = dealRoot.join("secondInvestment", JoinType.LEFT);
    Join<InvestmentEntity, Fund> firstInvFundJoin = dealFirstInvJoin.join("investmentEntity", JoinType.LEFT);
    Join<InvestmentEntity, Fund> secondInvFundJoin = dealSecondInvJoin.join("investmentEntity", JoinType.LEFT);

    dealExistsSubquery.select(dealRoot)
        .where(
            builder.and(
                builder.in(dealRoot.get("id")).value(dealSubquery),
                builder.equal(dealRoot.get("company"), fcCompanyJoin),
                builder.or(
                    builder.equal(firstInvFundJoin.get("id"), fcFundJoin.get("id")),
                    builder.equal(secondInvFundJoin.get("id"), fcFundJoin.get("id"))
                )
            )
        );

    fcSubquery.select(fcRoot)
        .where(
            builder.and(
                builder.equal(fcWorkingsJoin.get("id"), root.get("id")),
                builder.exists(dealExistsSubquery)
            )
        );

    return builder.exists(fcSubquery);
  }

  private Predicate createDealInvesmentCashflowDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> dealSubquery) {
    List<Long> singularValueIds = getCashflowSingularValueIdsForDeals(dealSubquery);

    Set<Long> documentIds = extractDocumentIdsFromSingularValues(singularValueIds);

    return root.get("id").in(documentIds);
  }

  private Set<Long> extractDocumentIdsFromSingularValues(List<Long> singularValueIds) {
    if (singularValueIds.isEmpty()) {
      return Collections.emptySet();
    }

    if (entityManager == null) {
      return Collections.emptySet();
    }
    List<CashflowFieldSingularValue> singularValues = entityManager
        .createQuery("SELECT sv FROM CashflowFieldSingularValue sv WHERE sv.id IN :ids", CashflowFieldSingularValue.class)
        .setParameter("ids", singularValueIds)
        .getResultList();

    Set<Long> documentIds = new HashSet<>();
    for (CashflowFieldSingularValue singularValue : singularValues) {
      List<Long> ids = extractDocumentIdsFromJson(singularValue.getValue(), true);
      documentIds.addAll(ids);
    }

    return documentIds;
  }

  private List<Long> extractDocumentIdsFromJson(String jsonString, boolean isCustomFieldRelated) {
    try {
      ObjectMapper objectMapper = new ObjectMapper();
      JsonNode rootNode = objectMapper.readTree(jsonString);

      return isCustomFieldRelated
          ? extractIdsFromArray(rootNode)
          : extractIdsFromJsonObject(rootNode);
    } catch (Exception e) {
      return Collections.emptyList();
    }
  }

  private List<Long> extractIdsFromArray(JsonNode arrayNode) {
    if (!arrayNode.isArray()) {
      return Collections.emptyList();
    }

    return StreamSupport.stream(arrayNode.spliterator(), false)
        .map(node -> node.get("id"))
        .filter(Objects::nonNull)
        .filter(JsonNode::isNumber)
        .map(JsonNode::asLong)
        .collect(Collectors.toList());
  }

  public List<Long> extractIdsFromJsonObject(JsonNode jsonNode) {
    List<Long> documentIds = new ArrayList<>();

    if (jsonNode.isArray()) {
      documentIds.addAll(extractIdsFromArray(jsonNode));
    } else if (jsonNode.isObject()) {
      jsonNode.fields().forEachRemaining(entry -> {
        JsonNode value = entry.getValue();
        if (value.isArray()) {
          documentIds.addAll(extractIdsFromArray(value));
        }
      });
    }

    return documentIds;
  }

  private List<Long> getCashflowSingularValueIdsForDeals(Subquery<Long> dealSubquery) {
    if (entityManager == null) {
      return Collections.emptyList();
    }
    CriteriaBuilder cb = entityManager.getCriteriaBuilder();
    CriteriaQuery<Long> query = cb.createQuery(Long.class);
    Root<FundCashflow> fcRoot = query.from(FundCashflow.class);

    Join<FundCashflow, CashflowFieldValues> fcFieldValuesJoin = fcRoot.join("cashflowFieldValues", JoinType.INNER);
    Join<CashflowFieldValues, CashflowFields> fcFieldsJoin = fcFieldValuesJoin.join("cashflowField", JoinType.INNER);
    Join<CashflowFieldValues, CashflowFieldSingularValue> fcSingularValueJoin = fcFieldValuesJoin.join("values", JoinType.INNER);
    Join<FundCashflow, Company> fcCompanyJoin = fcRoot.join("company", JoinType.INNER);
    Join<FundCashflow, Fund> fcFundJoin = fcRoot.join("fund", JoinType.INNER);

    Subquery<Deal> dealExistsSubquery = query.subquery(Deal.class);
    Root<Deal> dealRoot = dealExistsSubquery.from(Deal.class);
    Join<Deal, InvestmentEntity> dealFirstInvJoin = dealRoot.join("firstInvestment", JoinType.LEFT);
    Join<Deal, InvestmentEntity> dealSecondInvJoin = dealRoot.join("secondInvestment", JoinType.LEFT);
    Join<InvestmentEntity, Fund> firstInvFundJoin = dealFirstInvJoin.join("investmentEntity", JoinType.LEFT);
    Join<InvestmentEntity, Fund> secondInvFundJoin = dealSecondInvJoin.join("investmentEntity", JoinType.LEFT);

    dealExistsSubquery.select(dealRoot)
        .where(
            cb.and(
                cb.in(dealRoot.get("id")).value(dealSubquery),
                cb.equal(dealRoot.get("company"), fcCompanyJoin),
                cb.or(
                    cb.equal(firstInvFundJoin, fcFundJoin),
                    cb.equal(secondInvFundJoin, fcFundJoin)
                )
            )
        );

    query.select(fcSingularValueJoin.get("id"))
        .where(
            cb.and(
                cb.equal(fcFieldsJoin.get("fieldType"), CashflowFieldTypeEnum.FILE),
                cb.exists(dealExistsSubquery)
            )
        );

    return entityManager.createQuery(query).getResultList();
  }


  private Predicate createDealMeetingDocsPredicate(Root<Document> root, AbstractQuery<?> query, Subquery<Long> dealSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Meeting> meetingRoot = documentSubquery.from(Meeting.class);
    Join<Meeting, Document> documentJoin = meetingRoot.join("attachments");
    Join<Meeting, Company> companyJoin = meetingRoot.join("company");
    Join<Company, Deal> dealJoin = companyJoin.join("deals");

    documentSubquery.select(documentJoin.get("id"))
        .where(dealJoin.get("id").in(dealSubquery));
    Predicate meetingPredicate = root.get("id").in(documentSubquery);
    return meetingPredicate;
  }

  private Predicate createDealActivitiesRelatedToMeetingAndActivitiesPredicate(Root<Document> root, AbstractQuery<?> query,
      Subquery<Long> dealSubquery) {
    Subquery<Long> companySubquery = query.subquery(Long.class);
    Root<Deal> dealRootForCompany = companySubquery.from(Deal.class);
    companySubquery.select(dealRootForCompany.get("company").get("id"))
        .where(dealRootForCompany.get("id").in(dealSubquery));
    Subquery<Long> activitySubquery = query.subquery(Long.class);
    Root<Activity> activityRoot = activitySubquery.from(Activity.class);
    Join<Activity, AfricinvestEntitySummary> relatedToJoin = activityRoot.join("relatedTo");
    activitySubquery.select(activityRoot.get("id"))
        .where(relatedToJoin.get("id").in(companySubquery));
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Activity> activityRootForDocs = documentSubquery.from(Activity.class);
    Join<Activity, Document> documentsJoin = activityRootForDocs.join("documents");
    documentSubquery.select(documentsJoin.get("id"))
        .where(activityRootForDocs.get("id").in(activitySubquery));
    return root.get("id").in(documentSubquery);
  }

  private Predicate createFundPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder, Subquery<Long> fundSubquery) {
    return builder.or(root.get("africinvestEntity").get("id").in(fundSubquery),
        root.join("relatedTo", JoinType.LEFT).get("id").in(fundSubquery));
  }

  private Predicate createFundFollowUpPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> fundSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<FollowUp> followUpRoot = documentSubquery.from(FollowUp.class);
    Join<FollowUp, Document> documentsJoin = followUpRoot.join("documents");
    Join<FollowUp, AfricinvestEntitySummary> relatedToJoin = followUpRoot.join("relatedTo");
    Predicate followUpPredicate = relatedToJoin.get("id").in(fundSubquery);
    documentSubquery.select(documentsJoin.get("id")).where(followUpPredicate);
    return root.get("id").in(documentSubquery);
  }

  private Predicate createFundActivitiesPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> fundSubquery) {
    Subquery<Long> fundActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> fundActivityRoot = fundActivitiesSubquery.from(Activity.class);
    Join<Activity, AfricinvestEntitySummary> relatedToJoin = fundActivityRoot.join("relatedTo", JoinType.INNER);

    fundActivitiesSubquery.select(fundActivityRoot.get("id"))
        .where(relatedToJoin.get("id").in(fundSubquery));

    Subquery<Long> accessibleActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> activityRoot = accessibleActivitiesSubquery.from(Activity.class);
    accessibleActivitiesSubquery.select(activityRoot.get("id"))
        .where(this.accessRightsActivitySpecification != null ?
            this.accessRightsActivitySpecification.toCustomPredicate(activityRoot, query, builder) :
            builder.conjunction());

    Subquery<Long> validActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> validActivityRoot = validActivitiesSubquery.from(Activity.class);
    validActivitiesSubquery.select(validActivityRoot.get("id"))
        .where(builder.and(
            validActivityRoot.get("id").in(fundActivitiesSubquery),
            validActivityRoot.get("id").in(accessibleActivitiesSubquery)
        ));

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Activity> docActivityRoot = documentSubquery.from(Activity.class);
    Join<Activity, Document> docJoin = docActivityRoot.join("documents", JoinType.INNER);
    documentSubquery.select(docJoin.get("id"))
        .where(docActivityRoot.get("id").in(validActivitiesSubquery));

    return root.get("id").in(documentSubquery);
  }

  private Predicate createFundFundRaisingActivitiesPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> fundSubquery) {
    Subquery<Long> activitySubquery = query.subquery(Long.class);
    Root<Activity> activityRoot = activitySubquery.from(Activity.class);
    Join<Activity, AfricinvestEntitySummary> relatedToJoin = activityRoot.join("relatedTo");
    activitySubquery.select(activityRoot.get("id"))
        .where(builder.and(relatedToJoin.get("id").in(fundSubquery), builder.isTrue(activityRoot.get("fundRaising").as(Boolean.class))));

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Activity> activityRootForDocs = documentSubquery.from(Activity.class);
    Join<Activity, Document> documentsJoin = activityRootForDocs.join("documents");
    documentSubquery.select(documentsJoin.get("id"))
        .where(activityRootForDocs.get("id").in(activitySubquery));
    return root.get("id").in(documentSubquery);
  }

  private Predicate createFundEventPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> fundSubquery) {
    Subquery<Long> eventSubquery = query.subquery(Long.class);
    Root<Event> eventRoot = eventSubquery.from(Event.class);
    Join<Event, Fund> relatedToJoin = eventRoot.join("funds");
    eventSubquery.select(eventRoot.get("id"))
        .where(builder.and(relatedToJoin.get("id").in(fundSubquery)));

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Event> eventRootForDocs = documentSubquery.from(Event.class);
    Join<Event, Document> documentsJoin = eventRootForDocs.join("documents");
    documentSubquery.select(documentsJoin.get("id"))
        .where(eventRootForDocs.get("id").in(eventSubquery));
    return root.get("id").in(documentSubquery);
  }

  private Predicate createFundForumDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> fundSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Post> postRoot = documentSubquery.from(Post.class);
    Join<Post, Document> postDocumentJoin = postRoot.join("document", JoinType.INNER);
    Join<Post, Fund> postFundJoin = postRoot.join("entitySummary", JoinType.INNER);
    documentSubquery.select(postDocumentJoin.get("id"))
        .where(builder.in(postFundJoin.get("id")).value(fundSubquery));
    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createFundCashflowDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> fundSubquery) {
    List<Long> singularValueIds = getCashflowSingularValueIdsForFunds(fundSubquery);

    Set<Long> documentIds = extractDocumentIdsFromSingularValues(singularValueIds);

    return root.get("id").in(documentIds);
  }

  private List<Long> getCashflowSingularValueIdsForFunds(Subquery<Long> fundSubquery) {
    if (entityManager == null) {
      return Collections.emptyList();
    }
    CriteriaBuilder cb = entityManager.getCriteriaBuilder();
    CriteriaQuery<Long> query = cb.createQuery(Long.class);
    Root<FundCashflow> fcRoot = query.from(FundCashflow.class);

    Join<FundCashflow, CashflowFieldValues> fcFieldValuesJoin = fcRoot.join("cashflowFieldValues", JoinType.INNER);
    Join<CashflowFieldValues, CashflowFields> fcFieldsJoin = fcFieldValuesJoin.join("cashflowField", JoinType.INNER);
    Join<CashflowFieldValues, CashflowFieldSingularValue> fcSingularValueJoin = fcFieldValuesJoin.join("values", JoinType.INNER);
    Join<FundCashflow, Fund> fcFundJoin = fcRoot.join("fund", JoinType.INNER);

    query.select(fcSingularValueJoin.get("id"))
        .where(
            cb.and(
                cb.equal(fcFieldsJoin.get("fieldType"), CashflowFieldTypeEnum.FILE),
                fcFundJoin.get("id").in(fundSubquery)
            )
        );

    return entityManager.createQuery(query).getResultList();
  }

  private Predicate createCompanyPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> companySubquery) {
    Predicate companyDocumentPredicate = builder.or(root.get("africinvestEntity").get("id").in(companySubquery),
        root.get("company").get("id").in(companySubquery), root.join("relatedTo", JoinType.LEFT).get("id").in(companySubquery));
    return companyDocumentPredicate;
  }

  private Predicate createCompanyActivitesDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> companySubquery) {

    Subquery<Long> companyActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> companyActivityRoot = companyActivitiesSubquery.from(Activity.class);
    Join<Activity, AfricinvestEntitySummary> relatedToJoin = companyActivityRoot.join("relatedTo", JoinType.LEFT);

    companyActivitiesSubquery.select(companyActivityRoot.get("id"))
        .where(relatedToJoin.get("id").in(companySubquery));

    Subquery<Long> accessibleActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> activityRoot = accessibleActivitiesSubquery.from(Activity.class);
    accessibleActivitiesSubquery.select(activityRoot.get("id"))
        .where(this.accessRightsActivitySpecification.toCustomPredicate(activityRoot, query, builder));

    Subquery<Long> validActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> validActivityRoot = validActivitiesSubquery.from(Activity.class);
    validActivitiesSubquery.select(validActivityRoot.get("id"))
        .where(builder.and(
            validActivityRoot.get("id").in(companyActivitiesSubquery),
            validActivityRoot.get("id").in(accessibleActivitiesSubquery)
        ));

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Activity> docActivityRoot = documentSubquery.from(Activity.class);
    Join<Activity, Document> docJoin = docActivityRoot.join("documents", JoinType.LEFT);
    documentSubquery.select(docJoin.get("id"))
        .where(docActivityRoot.get("id").in(validActivitiesSubquery));

    return root.get("id").in(documentSubquery);
  }

  private Predicate createCompanyFollowUpDocsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> companySubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<FollowUp> followUpRoot = documentSubquery.from(FollowUp.class);
    Join<FollowUp, Document> documentsJoin = followUpRoot.join("documents");
    Join<FollowUp, AfricinvestEntitySummary> relatedToJoin = followUpRoot.join("relatedTo");
    Predicate followUpPredicate = relatedToJoin.get("id").in(companySubquery);
    documentSubquery.select(documentsJoin.get("id")).where(followUpPredicate);
    return root.get("id").in(documentSubquery);
  }

  private Predicate createContactDocumentPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> contactSubquery) {
    Predicate contactDocumentPredicate = builder.or(root.get("africinvestEntity").get("id").in(contactSubquery),
        root.get("contact").get("id").in(contactSubquery), root.join("relatedTo", JoinType.LEFT).get("id").in(contactSubquery));
    return contactDocumentPredicate;
  }

  private Predicate createContactProfilePredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> contactSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Contact> contactRoot = documentSubquery.from(Contact.class);
    documentSubquery.select(contactRoot.get("profilePicture").get("id"))
        .where(contactRoot.get("id").in(contactSubquery));

    return root.get("id").in(documentSubquery);
  }

  private Predicate createContactKYCPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> contactSubquery) {
    Predicate kycDocumentPredicate = root.join("kycContact", JoinType.LEFT).get("contact").get("id").in(contactSubquery);
    return kycDocumentPredicate;
  }

  private Predicate createContactActivitiesPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> contactSubquery) {

    Subquery<Long> contactActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> contactActivityRoot = contactActivitiesSubquery.from(Activity.class);

    Predicate extParticipantsPredicate = contactActivityRoot.join("extParticipants", JoinType.LEFT)
        .get("id").in(contactSubquery);

    Predicate relatedToPredicate = contactActivityRoot.join("relatedTo", JoinType.LEFT)
        .get("id").in(contactSubquery);

    contactActivitiesSubquery.select(contactActivityRoot.get("id"))
        .where(builder.or(extParticipantsPredicate, relatedToPredicate));

    Subquery<Long> accessibleActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> activityRoot = accessibleActivitiesSubquery.from(Activity.class);
    accessibleActivitiesSubquery.select(activityRoot.get("id"))
        .where(this.accessRightsActivitySpecification.toCustomPredicate(activityRoot, query, builder));

    Subquery<Long> combinedActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> combinedRoot = combinedActivitiesSubquery.from(Activity.class);
    combinedActivitiesSubquery.select(combinedRoot.get("id"))
        .where(builder.and(
            combinedRoot.get("id").in(contactActivitiesSubquery),
            combinedRoot.get("id").in(accessibleActivitiesSubquery)
        ));

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Activity> docActivityRoot = documentSubquery.from(Activity.class);
    Join<Activity, Document> docJoin = docActivityRoot.join("documents", JoinType.LEFT);
    documentSubquery.select(docJoin.get("id"))
        .where(docActivityRoot.get("id").in(combinedActivitiesSubquery));

    return root.get("id").in(documentSubquery);
  }

  private Predicate createContactFollowUpPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> contactSubquery) {
    Subquery<Long> followUpDocumentSubquery = query.subquery(Long.class);
    Root<FollowUp> followUpRoot = followUpDocumentSubquery.from(FollowUp.class);
    Join<FollowUp, Document> documentJoin = followUpRoot.join("documents", JoinType.LEFT);
    Predicate relatedToPredicate = followUpRoot.join("relatedTo", JoinType.LEFT).get("id").in(contactSubquery);
    followUpDocumentSubquery
        .select(documentJoin.get("id"))
        .where(relatedToPredicate);
    Predicate activitiesDocumentPredicate = root.get("id").in(followUpDocumentSubquery);
    return activitiesDocumentPredicate;
  }

  private Predicate createInvestorDocumentsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> investorSubquery) {
    return root.get("investor").get("id").in(investorSubquery);
  }

  private Predicate createInvestorKYCPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> investorSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<KYCInvestor> kycRoot = documentSubquery.from(KYCInvestor.class);
    Join<KYCInvestor, Document> kycDocJoin = kycRoot.join("documents", JoinType.INNER);
    Join<KYCInvestor, Investor> kycInvestorJoin = kycRoot.join("investor", JoinType.INNER);

    documentSubquery.select(kycDocJoin.get("id"))
        .where(builder.in(kycInvestorJoin.get("id")).value(investorSubquery));

    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createInvestorBankAccountPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> investorSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<BankAccount> bankAccountRoot = documentSubquery.from(BankAccount.class);
    Join<BankAccount, Document> bankAccountDocJoin = bankAccountRoot.join("documents", JoinType.INNER);
    Join<BankAccount, Investor> bankAccountInvestorJoin = bankAccountRoot.join("investor", JoinType.INNER);

    documentSubquery.select(bankAccountDocJoin.get("id"))
        .where(builder.in(bankAccountInvestorJoin.get("id")).value(investorSubquery));

    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createInvestorFundraisingPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> investorSubquery) {
    Subquery<Long> activitySubquery = query.subquery(Long.class);
    Root<Activity> activityRoot = activitySubquery.from(Activity.class);
    Join<Activity, AfricinvestEntitySummary> relatedToJoin = activityRoot.join("relatedTo");
    activitySubquery.select(activityRoot.get("id"))
        .where(
            builder.and(relatedToJoin.get("id").in(investorSubquery), builder.isTrue(activityRoot.get("fundRaising").as(Boolean.class))));

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Activity> activityRootForDocs = documentSubquery.from(Activity.class);
    Join<Activity, Document> documentsJoin = activityRootForDocs.join("documents");
    documentSubquery.select(documentsJoin.get("id"))
        .where(activityRootForDocs.get("id").in(activitySubquery));
    return root.get("id").in(documentSubquery);
  }

  private Predicate createVehicleFundraisingPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> investorVehicleSubquery) {
    Subquery<Long> parentInvestorSubquery = query.subquery(Long.class);
    Root<InvestorVehicle> vehicleRoot = parentInvestorSubquery.from(InvestorVehicle.class);
    parentInvestorSubquery.select(vehicleRoot.get("parentInvestor").get("id"))
        .where(vehicleRoot.get("id").in(investorVehicleSubquery));

    Subquery<Long> activitySubquery = query.subquery(Long.class);
    Root<Activity> activityRoot = activitySubquery.from(Activity.class);
    Join<Activity, AfricinvestEntitySummary> relatedToJoin = activityRoot.join("relatedTo");
    activitySubquery.select(activityRoot.get("id"))
        .where(builder.and(relatedToJoin.get("id").in(parentInvestorSubquery),
            builder.isTrue(activityRoot.get("fundRaising").as(Boolean.class))));

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Activity> activityRootForDocs = documentSubquery.from(Activity.class);
    Join<Activity, Document> documentsJoin = activityRootForDocs.join("documents");
    documentSubquery.select(documentsJoin.get("id"))
        .where(activityRootForDocs.get("id").in(activitySubquery));
    return root.get("id").in(documentSubquery);
  }

  private Predicate createInvestorFollowUpPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> investorSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<FollowUp> followUpRoot = documentSubquery.from(FollowUp.class);
    Join<FollowUp, Document> documentsJoin = followUpRoot.join("documents");
    Join<FollowUp, AfricinvestEntitySummary> relatedToJoin = followUpRoot.join("relatedTo");
    Predicate followUpPredicate = relatedToJoin.get("id").in(investorSubquery);
    documentSubquery.select(documentsJoin.get("id")).where(followUpPredicate);
    return root.get("id").in(documentSubquery);
  }

  private Predicate createVehicleFollowUpPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> investorVehicleSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<FollowUp> followUpRoot = documentSubquery.from(FollowUp.class);
    Join<FollowUp, Document> documentsJoin = followUpRoot.join("documents");
    Join<FollowUp, AfricinvestEntitySummary> relatedToJoin = followUpRoot.join("relatedTo");
    Predicate followUpPredicate = relatedToJoin.get("id").in(investorVehicleSubquery);
    documentSubquery.select(documentsJoin.get("id")).where(followUpPredicate);
    return root.get("id").in(documentSubquery);
  }

  private Predicate createInvestorActivitiesPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> investorSubquery) {
    Subquery<Long> investorActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> investorActivityRoot = investorActivitiesSubquery.from(Activity.class);
    Join<Activity, AfricinvestEntitySummary> relatedToJoin = investorActivityRoot.join("relatedTo", JoinType.LEFT);

    investorActivitiesSubquery.select(investorActivityRoot.get("id"))
        .where(relatedToJoin.get("id").in(investorSubquery));

    Subquery<Long> accessibleActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> activityRoot = accessibleActivitiesSubquery.from(Activity.class);
    accessibleActivitiesSubquery.select(activityRoot.get("id"))
        .where(this.accessRightsActivitySpecification != null ?
            this.accessRightsActivitySpecification.toCustomPredicate(activityRoot, query, builder) :
            builder.conjunction());

    Subquery<Long> validActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> validActivityRoot = validActivitiesSubquery.from(Activity.class);
    validActivitiesSubquery.select(validActivityRoot.get("id"))
        .where(builder.and(
            validActivityRoot.get("id").in(investorActivitiesSubquery),
            validActivityRoot.get("id").in(accessibleActivitiesSubquery)
        ));

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Activity> docActivityRoot = documentSubquery.from(Activity.class);
    Join<Activity, Document> docJoin = docActivityRoot.join("documents", JoinType.LEFT);
    documentSubquery.select(docJoin.get("id"))
        .where(docActivityRoot.get("id").in(validActivitiesSubquery));

    return root.get("id").in(documentSubquery);
  }

  private Predicate createVehicleActivitiesPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> investorVehicleSubquery) {

    Subquery<Long> parentInvestorSubquery = query.subquery(Long.class);
    Root<InvestorVehicle> vehicleRoot = parentInvestorSubquery.from(InvestorVehicle.class);
    parentInvestorSubquery.select(vehicleRoot.get("id"))
        .where(vehicleRoot.get("id").in(investorVehicleSubquery));

    Subquery<Long> vehicleActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> vehicleActivityRoot = vehicleActivitiesSubquery.from(Activity.class);
    Join<Activity, AfricinvestEntitySummary> relatedToJoin = vehicleActivityRoot.join("relatedTo", JoinType.LEFT);

    vehicleActivitiesSubquery.select(vehicleActivityRoot.get("id"))
        .where(relatedToJoin.get("id").in(parentInvestorSubquery));

    Subquery<Long> accessibleActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> activityRoot = accessibleActivitiesSubquery.from(Activity.class);
    accessibleActivitiesSubquery.select(activityRoot.get("id"))
        .where(this.accessRightsActivitySpecification != null ?
            this.accessRightsActivitySpecification.toCustomPredicate(activityRoot, query, builder) :
            builder.conjunction());

    Subquery<Long> validActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> validActivityRoot = validActivitiesSubquery.from(Activity.class);
    validActivitiesSubquery.select(validActivityRoot.get("id"))
        .where(builder.and(
            validActivityRoot.get("id").in(vehicleActivitiesSubquery),
            validActivityRoot.get("id").in(accessibleActivitiesSubquery)
        ));

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Activity> docActivityRoot = documentSubquery.from(Activity.class);
    Join<Activity, Document> docJoin = docActivityRoot.join("documents", JoinType.LEFT);
    documentSubquery.select(docJoin.get("id"))
        .where(docActivityRoot.get("id").in(validActivitiesSubquery));

    return root.get("id").in(documentSubquery);
  }

  private Predicate createVehicleDocumentsPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> investorVehicleSubquery) {
    return root.get("investor").get("id").in(investorVehicleSubquery);
  }

  private Predicate createVehicleKYCPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> investorVehicleSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<KYCInvestor> kycRoot = documentSubquery.from(KYCInvestor.class);
    Join<KYCInvestor, Document> kycDocJoin = kycRoot.join("documents", JoinType.INNER);
    documentSubquery.select(kycDocJoin.get("id"))
        .where(builder.in(kycRoot.get("investorVehicle").get("id")).value(investorVehicleSubquery));

    return builder.in(root.get("id")).value(documentSubquery);
  }

  private Predicate createVehicleBankAccountPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> investorVehicleSubquery) {
    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<BankAccount> bankAccountRoot = documentSubquery.from(BankAccount.class);
    Join<BankAccount, Document> bankAccountDocJoin = bankAccountRoot.join("documents", JoinType.INNER);
    Join<BankAccount, Investor> bankAccountInvestorJoin = bankAccountRoot.join("investor", JoinType.INNER);

    documentSubquery.select(bankAccountDocJoin.get("id"))
        .where(builder.and(
            builder.equal(bankAccountInvestorJoin.type(), InvestorVehicle.class),
            builder.in(bankAccountInvestorJoin.get("id")).value(investorVehicleSubquery)
        ));
    return builder.in(root.get("id")).value(documentSubquery);
  }

  private boolean isDealRelated() {
    return dealSpecification != null && inPortfolioDealSpecification != null && accessRightsDealSpecification != null;
  }

  private void handleDealPredicates(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder, List<Predicate> predicateList) {
    if (dealSpecification == null || inPortfolioDealSpecification == null || accessRightsDealSpecification == null) {
      return;
    }

    Subquery<Long> dealSubquery = this.createDealSubquery(query, builder);

    Map<String, DealPredicateCreator> dealPredicates = new HashMap<>();
    dealPredicates.put(DocumentSections.Deal.DOCUMENTS, this::createDealDocumentsPredicate);
    dealPredicates.put(DocumentSections.Deal.ACTIVITIES_AND_MEETINGS, this::createDealActivitiesAndMeetingsPredicate);
    dealPredicates.put(DocumentSections.Deal.FEES, this::createDealFeesDocsPredicate);
    dealPredicates.put(DocumentSections.Deal.FINANCIALS, this::createDealFinancialsDocsPredicate);
    dealPredicates.put(DocumentSections.Deal.SHAREHOLDERS_AND_GOVERNANCE, this::createDealShareholderAndGovernanceDocsPredicate);
    dealPredicates.put(DocumentSections.Deal.FOLLOW_UP, this::createDealFollowDocsPredicate);
    dealPredicates.put(DocumentSections.Deal.METRICS, this::createDealMetricssDocsPredicate);
    dealPredicates.put(DocumentSections.Deal.FORUM, this::createDealForumDocsPredicate);
    dealPredicates.put(DocumentSections.Deal.IMPACT_DATA, this::createDealImpactDataDocsPredicate);
    dealPredicates.put(DocumentSections.Deal.ESG_DOCUMENTS, this::createDealEsgDocumentsDocsPredicate);
    dealPredicates.put(DocumentSections.Deal.VALUATION, this::createDealValuationsDocsPredicate);

    if (DocumentSections.Deal.INVESTMENT_AND_CASHFLOW.equals(originalDocumentSourceSection)) {
      Predicate combinedCashflowPredicate = createCombinedCashflowPredicate(
          root, query, builder, dealSubquery, true
      );
      predicateList.add(combinedCashflowPredicate);

    } else {
      DealPredicateCreator predicateCreator = dealPredicates.get(originalDocumentSourceSection);
      if (predicateCreator != null) {
        predicateList.add(predicateCreator.create(root, query, builder, dealSubquery));
      }
    }
  }

  private void handleFundPredicates(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder, List<Predicate> predicateList) {
    if (accessRightsFundSpecification == null) {
      return;
    }

    Subquery<Long> fundSubquery = this.createFundSubquery(query, builder);

    Map<String, FundPredicateCreator> fundPredicates = Map.of(
        DocumentSections.Fund.DOCUMENTS, this::createFundPredicate,
        DocumentSections.Fund.FOLLOW_UP, this::createFundFollowUpPredicate,
        DocumentSections.Fund.MEETINGS, this::createFundActivitiesPredicate,
        DocumentSections.Fund.FUNDRAISING, this::createFundFundRaisingActivitiesPredicate,
        DocumentSections.Fund.EVENT, this::createFundEventPredicate,
        DocumentSections.Fund.FORUM, this::createFundForumDocsPredicate
    );

    if (DocumentSections.Fund.CASHFLOWS.equals(originalDocumentSourceSection)) {
      Predicate combinedCashflowPredicate = createCombinedCashflowPredicate(
          root, query, builder, fundSubquery, false
      );
      predicateList.add(combinedCashflowPredicate);
    } else if (DocumentSections.Fund.MEETINGS.equals(originalDocumentSourceSection)) {
      Predicate combinedActivitiesPredicate = createCombinedActivitiesPredicate(
          root, query, builder, fundSubquery, "FUND"
      );
      predicateList.add(combinedActivitiesPredicate);
    } else {
      FundPredicateCreator predicateCreator = fundPredicates.get(originalDocumentSourceSection);
      if (predicateCreator != null) {
        predicateList.add(predicateCreator.create(root, query, builder, fundSubquery));
      }
    }
  }

  private void handleCompanyPredicates(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      List<Predicate> predicateList) {
    if (accessRightsCompanySpecification == null || (isDealRelated() && !isCrossModulesSection)) {
      return;
    }
    Subquery<Long> companySubquery = createCompanySubQuery(query, builder);
    Map<String, CompanyPredicateCreator> companyPredicates = Map.of(
        DocumentSections.Company.DOCUMENTS, this::createCompanyPredicate,
        DocumentSections.Company.FOLLOW_UP, this::createCompanyFollowUpDocsPredicate
    );
    if (DocumentSections.Company.ACTIVITIES_AND_MEETINGS.equals(originalDocumentSourceSection)) {
      Predicate combinedActivitiesPredicate = createCombinedActivitiesPredicate(
          root, query, builder, companySubquery, "COMPANY"
      );
      predicateList.add(combinedActivitiesPredicate);
    } else {
      CompanyPredicateCreator predicateCreator = companyPredicates.get(originalDocumentSourceSection);
      if (predicateCreator != null) {
        predicateList.add(predicateCreator.create(root, query, builder, companySubquery));
      }
    }
  }

  private void handleContactPredicates(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      List<Predicate> predicateList) {
    if (accessRightsContactDocumentSpecification == null) {
      return;
    }

    Subquery<Long> contactSubquery = createContactSubquery(query, builder);

    Map<String, ContactPredicateCreator> contactPredicates = Map.of(
        DocumentSections.Contact.PROFILE, this::createContactProfilePredicate,
        DocumentSections.Contact.DOCUMENTS, this::createContactDocumentPredicate,
        DocumentSections.Contact.KYC, this::createContactKYCPredicate,
        DocumentSections.Contact.FOLLOW_UP, this::createContactFollowUpPredicate
    );

    if (DocumentSections.Contact.ACTIVITIES.equals(originalDocumentSourceSection)) {
      Predicate combinedActivitiesPredicate = createCombinedActivitiesPredicate(
          root, query, builder, contactSubquery, "CONTACT"
      );
      predicateList.add(combinedActivitiesPredicate);
    } else {
      ContactPredicateCreator predicateCreator = contactPredicates.get(originalDocumentSourceSection);
      if (predicateCreator != null) {
        predicateList.add(predicateCreator.create(root, query, builder, contactSubquery));
      }
    }
  }

  private void handleInvestorPredicates(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      List<Predicate> predicateList) {
    if (accessRightsInvestorSpecification == null) {
      return;
    }

    Subquery<Long> investorSubquery = createInvestorSubQuery(query, builder);

    Map<String, InvestorPredicateCreator> investorPredicates = Map.of(
        DocumentSections.Investor.KYC_DOCUMENTS, this::createInvestorDocumentsPredicate,
        DocumentSections.Investor.KYC, this::createInvestorKYCPredicate,
        DocumentSections.Investor.BANK_ACCOUNTS, this::createInvestorBankAccountPredicate,
        DocumentSections.Investor.FUND_RAISING, this::createInvestorFundraisingPredicate,
        DocumentSections.Investor.FOLLOW_UP, this::createInvestorFollowUpPredicate
    );
    if (DocumentSections.Investor.ACTIVITIES.equals(originalDocumentSourceSection) && originalDocumentSourceModule.equals("INVESTOR")) {
      Predicate combinedActivitiesPredicate = createCombinedActivitiesPredicate(
          root, query, builder, investorSubquery, "INVESTOR"
      );
      predicateList.add(combinedActivitiesPredicate);
    } else {
      InvestorPredicateCreator predicateCreator = investorPredicates.get(originalDocumentSourceSection);
      if (predicateCreator != null) {
        predicateList.add(predicateCreator.create(root, query, builder, investorSubquery));
      }
    }
  }

  private void handleVehiclePredicates(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      List<Predicate> predicateList) {
    if (accessRightsInvestorVehicleSpecification == null) {
      return;
    }

    Subquery<Long> investorVehicleSubquery = createVehicleSubQuery(
        query, builder);

    Map<String, InvestorVehiclePredicateCreator> investorPredicates = Map.of(
        DocumentSections.Investor.KYC_DOCUMENTS, this::createVehicleDocumentsPredicate,
        DocumentSections.Investor.KYC, this::createVehicleKYCPredicate,
        DocumentSections.Investor.BANK_ACCOUNTS, this::createVehicleBankAccountPredicate,
        DocumentSections.Investor.FUND_RAISING, this::createVehicleFundraisingPredicate,
        DocumentSections.Investor.FOLLOW_UP, this::createVehicleFollowUpPredicate
    );
    if (DocumentSections.Investor.ACTIVITIES.equals(originalDocumentSourceSection) && originalDocumentSourceModule.equals("VEHICLE")) {
      Predicate combinedActivitiesPredicate = createCombinedActivitiesPredicate(
          root, query, builder, investorVehicleSubquery, "VEHICLE"
      );
      predicateList.add(combinedActivitiesPredicate);
    } else {
      InvestorVehiclePredicateCreator predicateCreator = investorPredicates.get(originalDocumentSourceSection);
      if (predicateCreator != null) {
        predicateList.add(predicateCreator.create(root, query, builder, investorVehicleSubquery));
      }
    }
  }

  private void handleCommitteePredicates(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      List<Predicate> predicateList) {
    if (accessRightsCommitteeMeetingSpecification == null) {
      return;
    }
    Subquery<Long> committeeMeetingSubquery = createCommitteeSubQuery(
        query, builder);

    Map<String, CommitteePredicateCreator> committeePredicateCreatorMap = Map.of(
        DocumentSections.Committee.PROFILE, this::createMeetingDocumentsPredicate,
        DocumentSections.Committee.FOLLOW_UP, this::createFollowUpDocumentsPredicate
    );

    CommitteePredicateCreator predicateCreator = committeePredicateCreatorMap.get(originalDocumentSourceSection);
    if (predicateCreator != null) {
      predicateList.add(predicateCreator.create(root, query, builder, committeeMeetingSubquery));
    }

  }

  private void handleSPVPredicate(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      List<Predicate> predicateList) {
    if (originalDocumentSourceModule.equals("SPV")) {
      Subquery<Long> sub = query.subquery(Long.class);
      Root<BankAccount> ba = sub.from(BankAccount.class);
      Join<BankAccount, SPV> spvJoin = ba.join("spv", JoinType.LEFT);
      Join<BankAccount, Document> docJoin = ba.join("documents", JoinType.LEFT);

      sub.select(docJoin.get("id"))
          .where(builder.isNotNull(spvJoin.get("id")));
      Predicate spvBankAccountPredicate = root.get("id").in(sub);

      Predicate spvPredicate = this.createSPVDocuments(root, query, builder);
      predicateList.add(builder.or(spvPredicate, spvBankAccountPredicate));
    }
  }

  private Predicate createMeetingDocumentsPredicate(
      Root<Document> root,
      AbstractQuery<?> query,
      CriteriaBuilder builder,
      Subquery<Long> allowedCommitteeIdsSubquery
  ) {
    Subquery<Document> meetingDocumentsSubquery =
        createMeetingDocumentsSubquery(query, builder, allowedCommitteeIdsSubquery);

    return root.in(meetingDocumentsSubquery);
  }

  private Subquery<Document> createMeetingDocumentsSubquery(
      AbstractQuery<?> query,
      CriteriaBuilder builder,
      Subquery<Long> allowedCommitteeIdsSubquery
  ) {
    Subquery<Document> sq = query.subquery(Document.class);
    Root<CommitteeMeeting> cm = sq.from(CommitteeMeeting.class);

    Join<CommitteeMeeting, Document> docs = cm.join("documents", JoinType.LEFT);

    sq.select(docs)
        .where(cm.get("id").in(allowedCommitteeIdsSubquery));

    return sq;
  }

  private Predicate createFollowUpDocumentsPredicate(
      Root<Document> root,
      AbstractQuery<?> query,
      CriteriaBuilder builder,
      Subquery<Long> allowedCommitteeIdsSubquery
  ) {
    Subquery<Document> followUpDocumentsSubquery =
        createFollowUpDocumentsSubquery(query, builder, allowedCommitteeIdsSubquery);

    return root.in(followUpDocumentsSubquery);
  }

  private Subquery<Document> createFollowUpDocumentsSubquery(
      AbstractQuery<?> query,
      CriteriaBuilder builder,
      Subquery<Long> allowedCommitteeIdsSubquery
  ) {
    Subquery<Document> sq = query.subquery(Document.class);
    Root<CommitteeFollowUp> fu = sq.from(CommitteeFollowUp.class);

    Join<CommitteeFollowUp, Document> attachments = fu.join("attachement", JoinType.LEFT);

    sq.select(attachments)
        .where(fu.get("committee").get("id").in(allowedCommitteeIdsSubquery));

    return sq;
  }

  Predicate createSPVDocuments(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> sub = query.subquery(Long.class);
    Root<SPV> spvRoot = sub.from(SPV.class);
    Join<SPV, Document> docJoin = spvRoot.join("documents");
    sub.select(docJoin.get("id"));
    return root.get("id").in(sub);
  }

  private <T> Predicate createCombinedCashflowPredicate(
      Root<Document> root,
      AbstractQuery<?> query,
      CriteriaBuilder builder,
      Subquery<T> primarySubquery,
      boolean isDealPrimary
  ) {
    Predicate primaryCashflowPredicate;
    Predicate secondaryCashflowPredicate = builder.disjunction();

    if (isDealPrimary) {
      primaryCashflowPredicate = createDealInvesmentCashflowDocsPredicate(root, query, builder, (Subquery<Long>) primarySubquery);

      if (accessRightsFundSpecification != null) {
        Subquery<Long> fundSubquery = createFundSubquery(query, builder);
        secondaryCashflowPredicate = createFundCashflowDocsPredicate(root, query, builder, fundSubquery);
      }
    } else {
      primaryCashflowPredicate = createFundCashflowDocsPredicate(root, query, builder, (Subquery<Long>) primarySubquery);

      if (isDealRelated()) {
        Subquery<Long> dealSubquery = createDealSubquery(query, builder);
        secondaryCashflowPredicate = createDealInvesmentCashflowDocsPredicate(root, query, builder, dealSubquery);
      }
    }

    return builder.or(primaryCashflowPredicate, secondaryCashflowPredicate);
  }

  private Subquery<Long> createDealSubquery(AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> dealSubquery = query.subquery(Long.class);
    Root<Deal> dealRoot = dealSubquery.from(Deal.class);

    Predicate dealPredicate = dealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
    Predicate inPortfolioDealPredicate = inPortfolioDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
    Predicate accessRightsDealPredicate = accessRightsDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);

    dealSubquery.select(dealRoot.get("id"))
        .where(builder.and(builder.or(dealPredicate, inPortfolioDealPredicate), accessRightsDealPredicate));

    return dealSubquery;
  }

  private Subquery<Long> createFundSubquery(AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> fundSubquery = query.subquery(Long.class);
    Root<Fund> fundRoot = fundSubquery.from(Fund.class);
    Predicate fundPredicate = accessRightsFundSpecification.toCustomPredicate(fundRoot, fundSubquery, builder);
    fundSubquery.select(fundRoot.get("id")).where(fundPredicate);
    return fundSubquery;
  }

  private Subquery<Long> createCompanySubQuery(AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> companySubquery = query.subquery(Long.class);
    Root<Company> companyRoot = companySubquery.from(Company.class);
    Predicate companyPredicate = accessRightsCompanySpecification.toCustomPredicate(companyRoot, companySubquery, builder);
    companySubquery.select(companyRoot.get("id")).where(companyPredicate);
    return companySubquery;
  }

  private Subquery<Long> createContactSubquery(AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> contactSubquery = query.subquery(Long.class);
    Root<Contact> contactRoot = contactSubquery.from(Contact.class);
    Predicate contactPredicate = accessRightsContactDocumentSpecification.toCustomPredicate(contactRoot, contactSubquery, builder);
    contactSubquery.select(contactRoot.get("id")).where(contactPredicate);
    return contactSubquery;
  }

  private Subquery<Long> createInvestorSubQuery(AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> investorSubquery = query.subquery(Long.class);
    Root<Investor> investorRoot = investorSubquery.from(Investor.class);
    Predicate investorPredicate = accessRightsInvestorSpecification.toCustomPredicate(investorRoot, investorSubquery, builder);
    investorSubquery.select(investorRoot.get("id")).where(investorPredicate);
    return investorSubquery;
  }

  private Subquery<Long> createVehicleSubQuery(AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> investorVehicleSubquery = query.subquery(Long.class);
    Root<InvestorVehicle> investorVehicleRoot = investorVehicleSubquery.from(InvestorVehicle.class);
    Predicate investorVehiclePredicate = accessRightsInvestorVehicleSpecification.toCustomPredicate(investorVehicleRoot,
        investorVehicleSubquery, builder);
    investorVehicleSubquery.select(investorVehicleRoot.get("id")).where(investorVehiclePredicate);
    return investorVehicleSubquery;
  }

  private Subquery<Long> createCommitteeSubQuery(AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> committeeMeetingSubquery = query.subquery(Long.class);
    Root<CommitteeMeeting> committeeMeetingRoot = committeeMeetingSubquery.from(CommitteeMeeting.class);
    Predicate customPredicate = accessRightsCommitteeMeetingSpecification.toCustomPredicate(committeeMeetingRoot,
        committeeMeetingSubquery, builder);
    committeeMeetingSubquery.select(committeeMeetingRoot.get("id")).where(customPredicate);
    return committeeMeetingSubquery;
  }

  private <T> Predicate createCombinedActivitiesPredicate(
      Root<Document> root,
      AbstractQuery<?> query,
      CriteriaBuilder builder,
      Subquery<Long> primarySubquery,
      String primaryType
  ) {
    List<Predicate> activityPredicates = new ArrayList<>();

    switch (primaryType) {
      case "CONTACT":
        activityPredicates.add(createContactActivitiesPredicate(root, query, builder, primarySubquery));

        addCrossEntityPredicatesForContact(activityPredicates, root, query, builder);
        break;

      case "FUND":
        activityPredicates.add(createFundActivitiesPredicate(root, query, builder, primarySubquery));

        addCrossEntityPredicatesForFund(activityPredicates, root, query, builder);
        break;

      case "COMPANY":
        activityPredicates.add(createCompanyActivitesDocsPredicate(root, query, builder, primarySubquery));

        addCrossEntityPredicatesForCompany(activityPredicates, root, query, builder);
        break;

      case "INVESTOR":
        activityPredicates.add(createInvestorActivitiesPredicate(root, query, builder, primarySubquery));

        addCrossEntityPredicatesForInvestor(activityPredicates, root, query, builder);
        break;

      case "VEHICLE":
        activityPredicates.add(createVehicleActivitiesPredicate(root, query, builder, primarySubquery));

        addCrossEntityPredicatesForVehicle(activityPredicates, root, query, builder);
        break;
    }

    return activityPredicates.isEmpty()
        ? builder.disjunction()
        : builder.or(activityPredicates.toArray(new Predicate[0]));
  }

  private void addCrossEntityPredicatesForContact(List<Predicate> activityPredicates, Root<Document> root,
      AbstractQuery<?> query, CriteriaBuilder builder) {
    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = createFundSubquery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, fundSubquery, AfricinvestEntityEnumType.FUND,
          this::createContactInvolvementPredicate));
    }

    if (accessRightsCompanySpecification != null) {
      Subquery<Long> companySubquery = createCompanySubQuery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, companySubquery, AfricinvestEntityEnumType.COMPANY,
          this::createContactInvolvementPredicate));
    }

    if (accessRightsInvestorSpecification != null) {
      Subquery<Long> investorSubquery = createInvestorSubQuery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, investorSubquery, AfricinvestEntityEnumType.INVESTOR,
          this::createContactInvolvementPredicate));
    }

    if (accessRightsInvestorVehicleSpecification != null) {
      Subquery<Long> investorVehicleSubquery = createVehicleSubQuery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, investorVehicleSubquery, AfricinvestEntityEnumType.VEHICLE,
          this::createContactInvolvementPredicate));
    }
  }

  private void addCrossEntityPredicatesForFund(List<Predicate> activityPredicates, Root<Document> root,
      AbstractQuery<?> query, CriteriaBuilder builder) {
    if (accessRightsContactDocumentSpecification != null) {
      Subquery<Long> contactSubquery = createContactSubquery(query, builder);
      activityPredicates.add(createContactActivitiesRelatedToEntityPredicate(
          root, query, builder, contactSubquery, AfricinvestEntityEnumType.FUND));
    }

    if (accessRightsCompanySpecification != null) {
      Subquery<Long> companySubquery = createCompanySubQuery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, companySubquery, AfricinvestEntityEnumType.COMPANY, this::createFundInvolvementPredicate));
    }

    if (accessRightsInvestorSpecification != null) {
      Subquery<Long> investorSubquery = createInvestorSubQuery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, investorSubquery, AfricinvestEntityEnumType.INVESTOR, this::createFundInvolvementPredicate));
    }

    if (accessRightsInvestorVehicleSpecification != null) {
      Subquery<Long> investorVehicleSubquery = createVehicleSubQuery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, investorVehicleSubquery, AfricinvestEntityEnumType.VEHICLE, this::createFundInvolvementPredicate));
    }
  }

  private void addCrossEntityPredicatesForCompany(List<Predicate> activityPredicates, Root<Document> root,
      AbstractQuery<?> query, CriteriaBuilder builder) {
    if (accessRightsContactDocumentSpecification != null) {
      Subquery<Long> contactSubquery = createContactSubquery(query, builder);
      activityPredicates.add(createContactActivitiesRelatedToEntityPredicate(
          root, query, builder, contactSubquery, AfricinvestEntityEnumType.COMPANY));
    }

    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = createFundSubquery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, fundSubquery, AfricinvestEntityEnumType.FUND,
          this::createCompanyInvolvementPredicate));
    }

    if (accessRightsInvestorSpecification != null) {
      Subquery<Long> investorSubquery = createInvestorSubQuery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, investorSubquery, AfricinvestEntityEnumType.INVESTOR,
          this::createCompanyInvolvementPredicate));
    }

    if (accessRightsInvestorVehicleSpecification != null) {
      Subquery<Long> investorVehicleSubquery = createVehicleSubQuery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, investorVehicleSubquery, AfricinvestEntityEnumType.VEHICLE,
          this::createCompanyInvolvementPredicate));
    }
  }

  private void addCrossEntityPredicatesForInvestor(List<Predicate> activityPredicates, Root<Document> root,
      AbstractQuery<?> query, CriteriaBuilder builder) {
    if (accessRightsContactDocumentSpecification != null) {
      Subquery<Long> contactSubquery = createContactSubquery(query, builder);
      activityPredicates.add(createContactActivitiesRelatedToEntityPredicate(
          root, query, builder, contactSubquery, AfricinvestEntityEnumType.INVESTOR));
    }

    if (accessRightsCompanySpecification != null) {
      Subquery<Long> companySubquery = createCompanySubQuery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, companySubquery, AfricinvestEntityEnumType.COMPANY,
          this::createInvestorInvolvementPredicate));
    }

    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = createFundSubquery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, fundSubquery, AfricinvestEntityEnumType.FUND,
          this::createInvestorInvolvementPredicate));
    }
  }

  private void addCrossEntityPredicatesForVehicle(List<Predicate> activityPredicates, Root<Document> root,
      AbstractQuery<?> query, CriteriaBuilder builder) {
    if (accessRightsContactDocumentSpecification != null) {
      Subquery<Long> contactSubquery = createContactSubquery(query, builder);
      activityPredicates.add(createContactActivitiesRelatedToEntityPredicate(
          root, query, builder, contactSubquery, AfricinvestEntityEnumType.VEHICLE));
    }

    if (accessRightsCompanySpecification != null) {
      Subquery<Long> companySubquery = createCompanySubQuery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, companySubquery, AfricinvestEntityEnumType.COMPANY,
          this::createVehicleInvolvementPredicate));
    }

    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = createFundSubquery(query, builder);
      activityPredicates.add(createEntityActivitiesWithSecondaryEntityPredicate(
          root, query, builder, fundSubquery, AfricinvestEntityEnumType.FUND,
          this::createVehicleInvolvementPredicate));
    }
  }

  private <S> Predicate createEntityActivitiesWithSecondaryEntityPredicate(
      Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<S> primaryEntitySubquery, AfricinvestEntityEnumType primaryEntityType,
      InvolvementPredicateCreator involvementCreator) {

    Subquery<Long> primaryRelatedActivities = query.subquery(Long.class);
    Root<Activity> primaryRoot = primaryRelatedActivities.from(Activity.class);
    Join<Activity, AfricinvestEntitySummary> primaryRelation = primaryRoot.join("relatedTo", JoinType.INNER);

    Predicate primaryEntityPredicate = primaryEntityType == AfricinvestEntityEnumType.VEHICLE
        ? builder.equal(primaryRelation.get("subType"), AfricinvestEntityEnumType.VEHICLE.toString())
        : builder.equal(primaryRelation.get("type"), primaryEntityType);

    primaryRelatedActivities.select(primaryRoot.get("id"))
        .where(builder.and(
            primaryRelation.get("id").in(primaryEntitySubquery),
            primaryEntityPredicate
        ));

    Subquery<Long> activitySubquery = query.subquery(Long.class);
    Root<Activity> activityRoot = activitySubquery.from(Activity.class);

    Predicate involvementPredicate = involvementCreator.create(activityRoot, builder);

    activitySubquery.select(activityRoot.get("id"))
        .where(builder.and(
            activityRoot.get("id").in(primaryRelatedActivities),
            involvementPredicate
        ));

    return createDocumentPredicateFromActivitySubquery(root, query, builder, activitySubquery);
  }

  private Predicate createContactActivitiesRelatedToEntityPredicate(
      Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder,
      Subquery<Long> contactSubquery, AfricinvestEntityEnumType relatedEntityType) {

    Subquery<Long> contactActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> contactActivityRoot = contactActivitiesSubquery.from(Activity.class);

    Join<Activity, Contact> extParticipantsJoin = contactActivityRoot.join("extParticipants", JoinType.LEFT);

    Subquery<Long> entityRelatedSubquery = query.subquery(Long.class);
    Root<Activity> entityActivityRoot = entityRelatedSubquery.from(Activity.class);
    Join<Activity, AfricinvestEntitySummary> entityRelatedToJoin = entityActivityRoot.join("relatedTo", JoinType.LEFT);

    Predicate entityPredicate = relatedEntityType == AfricinvestEntityEnumType.VEHICLE
        ? builder.and(
        builder.equal(entityRelatedToJoin.get("type"), AfricinvestEntityEnumType.INVESTOR),
        builder.equal(entityRelatedToJoin.get("subType"), AfricinvestEntityEnumType.VEHICLE.toString())
    )
        : builder.and(
            builder.equal(entityRelatedToJoin.get("type"), relatedEntityType),
            builder.notEqual(entityRelatedToJoin.get("subType"), AfricinvestEntityEnumType.VEHICLE.toString()));

    entityRelatedSubquery.select(entityActivityRoot.get("id"))
        .where(entityPredicate);

    Predicate contactPredicate = builder.or(
        extParticipantsJoin.get("id").in(contactSubquery),
        contactActivityRoot.join("relatedTo", JoinType.LEFT).get("id").in(contactSubquery)
    );

    contactActivitiesSubquery.select(contactActivityRoot.get("id"))
        .where(builder.and(
            contactActivityRoot.get("id").in(entityRelatedSubquery),
            contactPredicate
        ));

    return createDocumentPredicateFromActivitySubquery(root, query, builder, contactActivitiesSubquery);
  }

  private Predicate createContactInvolvementPredicate(Root<Activity> activityRoot, CriteriaBuilder builder) {
    Join<Activity, Contact> extParticipantsJoin = activityRoot.join("extParticipants", JoinType.LEFT);
    Join<Activity, AfricinvestEntitySummary> contactRelatedToJoin = activityRoot.join("relatedTo", JoinType.LEFT);

    return builder.or(
        extParticipantsJoin.isNotNull(),
        builder.and(
            contactRelatedToJoin.isNotNull(),
            builder.equal(contactRelatedToJoin.get("type"), AfricinvestEntityEnumType.CONTACT)
        )
    );
  }

  private Predicate createFundInvolvementPredicate(Root<Activity> activityRoot, CriteriaBuilder builder) {
    Join<Activity, AfricinvestEntitySummary> companyRelatedToJoin = activityRoot.join("relatedTo", JoinType.LEFT);
    return builder.equal(companyRelatedToJoin.get("type"), AfricinvestEntityEnumType.FUND);
  }

  private Predicate createCompanyInvolvementPredicate(Root<Activity> activityRoot, CriteriaBuilder builder) {
    Join<Activity, AfricinvestEntitySummary> companyRelatedToJoin = activityRoot.join("relatedTo", JoinType.LEFT);
    return builder.equal(companyRelatedToJoin.get("type"), AfricinvestEntityEnumType.COMPANY);
  }

  private Predicate createInvestorInvolvementPredicate(Root<Activity> activityRoot, CriteriaBuilder builder) {
    Join<Activity, AfricinvestEntitySummary> investorRelatedToJoin = activityRoot.join("relatedTo", JoinType.LEFT);
    return builder.equal(investorRelatedToJoin.get("type"), AfricinvestEntityEnumType.INVESTOR);
  }

  private Predicate createVehicleInvolvementPredicate(Root<Activity> activityRoot, CriteriaBuilder builder) {
    Join<Activity, AfricinvestEntitySummary> vehicleRelatedToJoin = activityRoot.join("relatedTo", JoinType.LEFT);
    return builder.equal(vehicleRelatedToJoin.get("subType"), AfricinvestEntityEnumType.VEHICLE.toString());
  }

  private Predicate createDocumentPredicateFromActivitySubquery(Root<Document> root, AbstractQuery<?> query,
      CriteriaBuilder builder, Subquery<Long> activitySubquery) {
    Subquery<Long> accessibleActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> activityRoot = accessibleActivitiesSubquery.from(Activity.class);
    accessibleActivitiesSubquery.select(activityRoot.get("id"))
        .where(this.accessRightsActivitySpecification != null ?
            this.accessRightsActivitySpecification.toCustomPredicate(activityRoot, query, builder) :
            builder.conjunction());

    Subquery<Long> validActivitiesSubquery = query.subquery(Long.class);
    Root<Activity> validActivityRoot = validActivitiesSubquery.from(Activity.class);
    validActivitiesSubquery.select(validActivityRoot.get("id"))
        .where(builder.and(
            validActivityRoot.get("id").in(activitySubquery),
            validActivityRoot.get("id").in(accessibleActivitiesSubquery)
        ));

    Subquery<Long> documentSubquery = query.subquery(Long.class);
    Root<Activity> docActivityRoot = documentSubquery.from(Activity.class);
    Join<Activity, Document> docJoin = docActivityRoot.join("documents", JoinType.LEFT);
    documentSubquery.select(docJoin.get("id"))
        .where(docActivityRoot.get("id").in(validActivitiesSubquery));

    return root.get("id").in(documentSubquery);
  }

  @FunctionalInterface
  private interface DealPredicateCreator {

    Predicate create(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder, Subquery<Long> subquery);
  }

  @FunctionalInterface
  private interface FundPredicateCreator {

    Predicate create(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder, Subquery<Long> subquery);
  }

  @FunctionalInterface
  private interface CompanyPredicateCreator {

    Predicate create(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder, Subquery<Long> subquery);
  }

  @FunctionalInterface
  private interface ContactPredicateCreator {

    Predicate create(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder, Subquery<Long> subquery);
  }

  @FunctionalInterface
  private interface InvestorPredicateCreator {

    Predicate create(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder, Subquery<Long> subquery);
  }

  @FunctionalInterface
  private interface InvestorVehiclePredicateCreator {

    Predicate create(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder, Subquery<Long> subquery);
  }

  @FunctionalInterface
  private interface CommitteePredicateCreator {

    Predicate create(Root<Document> root, AbstractQuery<?> query, CriteriaBuilder builder, Subquery<Long> subquery);
  }

  @FunctionalInterface
  private interface InvolvementPredicateCreator {

    Predicate create(Root<Activity> activityRoot, CriteriaBuilder builder);
  }
}
