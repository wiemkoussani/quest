package com.africinvest.erp.repository.document;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.AiStatus;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long>,
        JpaSpecificationExecutor<Document>, RevisionRepository<Document, Long, Integer>, GenericDeleteRepository<Document, Long> {

    List<Document> findByCompany(Company company);

    List<Document> findByEsgCompany(Company company);

    List<Document> findByShareholdingCompany(Company company);

    List<Document> findByAffiliateCompany(Company company);

    List<Document> findByDeal(Deal deal);

    @Modifying
    @Query("DELETE FROM Document d WHERE d.company.id = :companyId OR d.affiliateCompany.id = :companyId OR d.esgCompany.id = :companyId OR d.shareholdingCompany.id = :companyId")
    void deleteByCompanyOrAffiliateOrEsgOrShareholdingCompany(@Param("companyId") Long companyId);

    public void deleteByKycContactContactId(Long id);

    public void deleteByContactId(Long id);

    @Modifying
    @Query(value = "update Document set deal = NULL where deal = ?1")
    public void dissociateByDeal(Deal deal);

    @Modifying
    @NativeQuery("delete from document__authorized_roles where authorizedRoles_id = ?1")
    public void dissociateDocumentByRole(Long roleId);

    @Modifying
    @NativeQuery("delete from process_artifact_instance_version__document_list where documentList_id in ?1")
    public void dissociateDocumentProcessInstanceVersionByDocuments(List<Long> documentsId);

    @Modifying
    @NativeQuery("delete from document__authorized_users where document_id in ?1")
    public void dissociateDocumentUsersByDocuments(List<Long> documentsId);

    public List<Document> findByAuthorizedUsersContains(AIUser user);

    public List<Document> findByBlackListedUsersContains(AIUser user);

    List<Document> findDocumentsByAfricinvestEntity_Id(Long id);

    void deleteDocumentsByAfricinvestEntity_Id(Long id);

    @Override
    List<Document> findAll();

    @Modifying
    @Query("update Document  set owner=null, ownerGhost=?2 where owner= ?1")
    void updateOwnerOnUserDelete(AIUser user, String userGhost);

    @Query("select doc from Document as doc where doc.owner.id = ?1 and doc.taskIsSent = false and doc.expireDate is not null")
    List<Document> findAllByUserId(Long userId);

    @Query("SELECT d FROM Document d JOIN FETCH d.owner o WHERE d.taskIsSent = false AND d.expireDate IS NOT NULL")
    List<Document> findAllPendingWithOwner();

    @Query("select doc.versions from Document as doc where doc.id=?1")
    List<Document> findVersionsByDocumentId(Long documentId);

    List<Document> findDocumentsByRelatedTo_Id(Long africinvestEntityId);

    List<Document> findByIdIn(List<Long> documentIds);

    @Modifying
    @NativeQuery("UPDATE document SET staging = false WHERE id = :id")
    void removeStagingTagFromDocument(@Param("id") Long id);

    @Modifying
    @Query("""
            UPDATE Document d
            SET d.staging = false
            WHERE d.id = :id AND (d.staging = true OR d.staging IS NULL)
            """)
    int removeStaging(@Param("id") Long id);


    @Query("SELECT d FROM Document d WHERE d.kycContact IS NOT NULL")
    List<Document> findAllContactKycDocuments();

    @Query("SELECT DISTINCT d FROM Document d JOIN d.categories c WHERE c.id = :categoryId")
    List<Document> findDocumentsByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT DISTINCT d FROM Document d WHERE d.year = :year")
    List<Document> findDocumentsByYear(@Param("year") Integer year);

    @Query("select d from Document d where d.esgCompany is not null")
    List<Document> findAllByEsgCompanyIsNotNull();

    @Query("select d from Document d where d.company is not null and d.deal is null")
    List<Document> findAllByCompanyIsNotNullAndDealIsNull();

    @Query("SELECT d.documentReference FROM Document d WHERE d.id = :documentId")
    String findDocumentReferenceById(@Param("documentId") Long documentId);

    @Query("Select d FROM Document d WHERE d.staging IS false AND d.isPrivate IS false")
    Page<Document> getDocumentsByStagingIsFalseAnsIsPrivateFalse(Pageable pageable);

    List<Document> findAllByIdIn(List<Long> ids);

    @Modifying
    @Transactional
    @Query("update Document d set d.documentReference = :reference , d.aiStatus = :aiStatus WHERE d.id = :id ")
    void updateReferenceAndStatusById(@Param("id") Long id, @Param("reference") String reference, @Param("aiStatus") AiStatus aiStatus);

    @Modifying
    @Transactional
    @Query("update Document d set d.aiStatus = :aiStatus WHERE d.id = :id ")
    void updateStatusById(Long id, AiStatus aiStatus);

    @Query("SELECT d.documentReference FROM Document d WHERE d.staging = false and d.isPrivate = false")
    List<String> getDocumentReferencesByStagingIsFalseAnsIsPrivateFalse();

    @Query("SELECT d.documentReference FROM Document d WHERE d.id IN :documentIds")
    List<String> getDocumentReferencesByIds(@Param("documentIds") List<Long> documentIds);

    @Modifying
    @NativeQuery("""
                delete from document__related_to
                where relatedTo_id = :summaryId
            """)
    void deleteRelatedToBySummaryId(@Param("summaryId") Long summaryId);

    @Query(value = """
      select d.id
      from document d
      where d.processArtifactInstanceVersion_id in (
        select uat.processArtifactInstanceVersion_id
        from upload_artifact_task uat
        where uat.id in (:uploadArtifactIds)
      )
      """, nativeQuery = true)
  List<Long> findDocumentIdsByUploadArtifactIds(@Param("uploadArtifactIds") List<Long> uploadArtifactIds);

    @Query("""
      SELECT d FROM Document d
      WHERE d.staging = false AND d.isPrivate = false
        AND d.documentReference IS NOT NULL AND d.aiStatus = com.africinvest.erp.domain.document.AiStatus.SUCCESS
      """)
    List<Document> findAllIndexedForSearch();

    @Query("""
      SELECT d FROM Document d
      WHERE d.staging = false AND d.isPrivate = false
        AND d.documentReference IS NOT NULL AND d.aiStatus = com.africinvest.erp.domain.document.AiStatus.SUCCESS
        AND LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))
      """)
    List<Document> findIndexedByNameContaining(@Param("name") String name);
}

