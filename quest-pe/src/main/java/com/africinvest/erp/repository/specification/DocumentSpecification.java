package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.domain.workflow.ProcessArtifactInstanceVersion;
import com.africinvest.erp.enumerations.DocumentLinkedToEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

public class DocumentSpecification implements FilterSpecification<Document> {

  List<DocumentLinkedToEnum> linkedToEnums;
  private List<Integer> years;
  private List<Long> categories;
  private List<Long> relatedToList;
  private List<Long> entityIds;
  private List<Long> lastVersionsIds;
  private List<Long> documentSources;

  public DocumentSpecification(List<Integer> years, List<Long> categories, List<Long> relatedToList,
      List<Long> entityIds, List<Long> lastVersionsIds,
      List<DocumentLinkedToEnum> linkedToEnums) {
    this.years = years;
    this.categories = categories;
    this.relatedToList = relatedToList;
    this.entityIds = entityIds;
    this.lastVersionsIds = lastVersionsIds;
    this.linkedToEnums = linkedToEnums;
  }

  public DocumentSpecification(List<Integer> years, List<Long> categories, List<Long> relatedToList,
      List<Long> entityIds, List<Long> lastVersionsIds,
      List<DocumentLinkedToEnum> linkedToEnums, List<Long> documentSources) {
    this.years = years;
    this.categories = categories;
    this.relatedToList = relatedToList;
    this.entityIds = entityIds;
    this.lastVersionsIds = lastVersionsIds;
    this.linkedToEnums = linkedToEnums;
    this.documentSources = documentSources;
  }

  @Override
  public Predicate toFilterPredicate(Root<Document> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();

    if (!categories.isEmpty()) {
      predicateList.add(root.join("categories", JoinType.LEFT).get("id").in(categories));
    }

    if (!years.isEmpty()) {
      predicateList.add(root.get("year").in(years));
    }

    if (!relatedToList.isEmpty()) {
      Join<Document, AfricinvestEntitySummary> relatedTo = root.join("relatedTo");
      predicateList.add(relatedTo.get("id").in(relatedToList));
    }

    predicateList.add(excludeDocumentVersions(root, query, builder));

    if (this.linkedToEnums.contains(DocumentLinkedToEnum.CONTACT)) {
      getLinkedToPredicate(root, "contact", predicateList);
    }

    if (this.linkedToEnums.contains(DocumentLinkedToEnum.FUND)) {
      getLinkedToPredicate(root, "africinvestEntity", predicateList);
    }

    if (this.linkedToEnums.contains(DocumentLinkedToEnum.COMPANY)) {
      String joinField = this.linkedToEnums.contains(DocumentLinkedToEnum.ESG) ? "esgCompany" : "company";
      Predicate companyPredicate = getLinkedToPredicate(root, joinField);
      Predicate moduleIsCompany = moduleEquals(root, builder, "COMPANY");
      predicateList.add(builder.and(companyPredicate, moduleIsCompany));
    }

    if (this.linkedToEnums.contains(DocumentLinkedToEnum.MISSION_REQUEST)) {
      getLinkedToPredicate(root, "request", predicateList);
    }

    if (this.linkedToEnums.contains(DocumentLinkedToEnum.MISSION)) {
      getLinkedToPredicate(root, "missionDoc", predicateList);
    }

    if (this.linkedToEnums.contains(DocumentLinkedToEnum.DEAL)) {
//      Join<Document, DocumentSource> docSourceJoin =
//          root.join("documentSource", JoinType.LEFT);
//      Predicate moduleIsDeal =
//          builder.equal(docSourceJoin.get("moduleName"), "DEAL");
      Predicate moduleIsDeal = moduleEquals(root, builder, "DEAL");
      if (entityIds != null && !entityIds.isEmpty()) {
        Predicate dealPredicate = getDealPredicate(root, query, builder);
        predicateList.add(builder.and(dealPredicate, moduleIsDeal));
      } else {
        predicateList.add(
            builder.and(root.get("deal").isNotNull(), moduleIsDeal)
        );
      }
    }

    if (this.linkedToEnums.contains(DocumentLinkedToEnum.INVESTOR)) {
      if (entityIds != null && !entityIds.isEmpty()) {
        var investorJoin = (root.join("investor", JoinType.LEFT));
        var investorJoinIdsPredicate = investorJoin.get("id").in(entityIds);
        predicateList.add(investorJoinIdsPredicate);
      } else {
        predicateList.add(
            builder.and(root.get("investor").isNotNull(), builder.equal(root.join("investor").get("entitySubType"), "Investor")));
      }
    }

    if (this.linkedToEnums.contains(DocumentLinkedToEnum.VEHICLE)) {
      if (entityIds != null && !entityIds.isEmpty()) {
        var investorJoin = (root.join("investor", JoinType.LEFT));
        var investorJoinIdsPredicate = investorJoin.get("id").in(entityIds);
        predicateList.add(investorJoinIdsPredicate);
      } else {
        predicateList.add(
            builder.and(root.get("investor").isNotNull(), builder.equal(root.join("investor").get("entitySubType"), "Vehicle")));
      }
    }

    if (this.linkedToEnums.contains(DocumentLinkedToEnum.ACTIVITY)) {
      getLinkedToPredicate(root, "activity", predicateList);
    }

    if (this.linkedToEnums.contains(DocumentLinkedToEnum.WORKFLOW)) {
      predicateList.add(root.get("processArtifactInstanceVersion").isNotNull());
    }
    if (!documentSources.isEmpty()) {
      predicateList.add(root.join("documentSource", JoinType.LEFT).get("id").in(documentSources));
    }
    query.orderBy(builder.asc(root.get("id")));
    return builder.and(predicateList.toArray(new Predicate[predicateList.size()]));
  }

  private void getLinkedToPredicate(Root<Document> root, String entityfield, List<Predicate> predicateList) {
    if (entityIds != null && !entityIds.isEmpty()) {
      var entityJoin = root.join(entityfield, JoinType.LEFT);
      var entityIdsPredicate = entityJoin.get("id").in(entityIds);
      predicateList.add(entityIdsPredicate);
    } else {
      predicateList.add(root.get(entityfield).isNotNull());
    }
  }

  private Predicate getLinkedToPredicate(Root<Document> root, String entityfield) {
    if (entityIds != null && !entityIds.isEmpty()) {
      var entityJoin = root.join(entityfield, JoinType.LEFT);
      var entityIdsPredicate = entityJoin.get("id").in(entityIds);
      return entityIdsPredicate;
    } else {
      return root.get(entityfield).isNotNull();
    }
  }

  public Predicate moduleEquals(
      Root<Document> root,
      CriteriaBuilder builder,
      String moduleName
  ) {
    Join<Document, DocumentSource> docSourceJoin =
        root.join("documentSource", JoinType.LEFT);
    return builder.equal(docSourceJoin.get("moduleName"), moduleName);
  }

  public Predicate excludeDocumentVersions(Root<Document> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> versionSubquery = query.subquery(Long.class);
    Root<Document> subRoot = versionSubquery.from(Document.class);
    Join<Document, Document> versionsJoin = subRoot.join("versions");
    versionSubquery.select(versionsJoin.get("id"));

    return builder.not(root.get("id").in(versionSubquery));

  }

  private Predicate getDealPredicate(Root<Document> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    var companyJoinField = this.linkedToEnums.contains(DocumentLinkedToEnum.ESG) ? "esgCompany" : "company";
    var dealJoin = root.join("deal", JoinType.LEFT);
    Predicate dealDocumentsPredicate = dealJoin.get("id").in(entityIds);
    var companyJoin = root.join(companyJoinField, JoinType.LEFT);
    Predicate companyNotNullPredicate = companyJoin.isNotNull();
    Predicate dealCompanyDocumentsPredicate = builder.and(companyNotNullPredicate, dealDocumentsPredicate);
    predicateList.add(dealCompanyDocumentsPredicate);

    if (this.lastVersionsIds != null && !this.lastVersionsIds.isEmpty()) {
      Subquery<Long> latestVersionSubquery = query.subquery(Long.class);
      Root<ProcessArtifactInstanceVersion> versionRoot = latestVersionSubquery.from(ProcessArtifactInstanceVersion.class);
      latestVersionSubquery.select(versionRoot.join("documentList", JoinType.LEFT).get("id"))
          .where(versionRoot.get("id").in(lastVersionsIds));
      Predicate dealArtifactsDocumentPredicate = root.get("id").in(latestVersionSubquery);
      predicateList.add(dealArtifactsDocumentPredicate);
    }

    return builder.or(predicateList.toArray(new Predicate[predicateList.size()]));
  }

}
