package com.africinvest.erp.repository.relations;

import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import jakarta.persistence.Tuple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

public interface DynamicLinkRepository
        extends JpaRepository<DynamicLink, Long>, JpaSpecificationExecutor<DynamicLink>, RevisionRepository<DynamicLink, Long, Integer>, GenericDeleteRepository<DynamicLink, Long> {

    DynamicLink findByEntitySummary_IdAndCompany_IdAndLinkType(
            Long contactId, Long companyId, String linkType);

    DynamicLink findByEntitySummary_IdAndCompany_IdAndLinkTypeAndTypeIdentifier(
            Long contactId, Long companyId, String linkType, String typeIdentifier);

    DynamicLink findByEntitySummary_IdAndTypeIdentifier(Long contactId, String typeIdentifier);

    DynamicLink findByCompany_IdAndTypeIdentifier(Long contactId, String typeIdentifier);

    DynamicLink findByEntitySummary_IdAndDeal_IdAndLinkTypeAndTypeIdentifier(
            Long contactId, Long dealId, String linkType, String typeIdentifier);

    @Query("select count(*) from DynamicLink dl where dl.entitySummary.id= :contactId")
    Integer findDynamicLinkNumber(Long contactId);

    DynamicLink findByEntitySummary_IdAndContact_IdAndLinkTypeAndTypeIdentifier(
            Long contactId, Long companyId, String linkType, String typeIdentifier);

    List<DynamicLink> findAllByEntitySummary_IdAndLinkTypeAndTypeIdentifier(
            Long companyId, String linkType, String typeIdentifier);

    List<DynamicLink> findAllByEntitySummary_IdAndTypeIdentifier(
            Long companyId, String typeIdentifier);

    List<DynamicLink> findAllByContact_IdAndLinkTypeAndTypeIdentifier(
            Long ContactId, String linkType, String typeIdentifier);

    DynamicLink findByEntitySummary_IdAndFund_IdAndLinkTypeAndTypeIdentifier(
            Long summaryId, Long fundId, String LinkType, String typeIdentifier);

    @Query(
            "select dl from DynamicLink dl"
                    + " where dl.entitySummary.id in (:summaryIdList)"
                    + " and dl.fund.id = :fundId"
                    + " and dl.typeIdentifier = :typeIdentifier")
    List<DynamicLink> findByEntitySummary_IdInAndFund_IdAndTypeIdentifier(
            List<Long> summaryIdList, Long fundId, String typeIdentifier);

    DynamicLink findByEntitySummary_IdAndInvestor_IdAndLinkTypeAndTypeIdentifier(
            Long summaryId, Long investorId, String linkType, String typeIdentifier);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.contact.id = :contactId "
                    + "OR dl.entitySummary.id = :entitySummaryId")
    void deleteByContact_IdOrEntitySummary_Id(
            @Param("contactId") Long contactId, @Param("entitySummaryId") Long entitySummaryId);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.company.id = :companyId "
                    + "OR dl.entitySummary.id = :entitySummaryId")
    void deleteByCompany_IdOrEntitySummary_Id(
            @Param("companyId") Long companyId, @Param("entitySummaryId") Long entitySummaryId);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.contact.id = :contactId "
                    + "AND dl.entitySummary.id = :entitySummaryId")
    void deleteByContact_IdAndEntitySummary_Id(
            @Param("contactId") Long contactId, @Param("entitySummaryId") Long entitySummaryId);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.company.id = :companyId "
                    + "AND dl.entitySummary.id = :entitySummaryId")
    void deleteByCompany_IdAndEntitySummary_Id(
            @Param("companyId") Long companyId, @Param("entitySummaryId") Long entitySummaryId);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.contact.id = :contactId "
                    + "AND dl.entitySummary.id = :entitySummaryId "
                    + "AND dl.linkType = :linkType")
    void deleteByContact_IdAndEntitySummary_IdAndLinkType(
            @Param("contactId") Long contactId,
            @Param("entitySummaryId") Long entitySummaryId,
            @Param("linkType") String linkType);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.contact.id = :contactId "
                    + "AND dl.entitySummary.id = :entitySummaryId "
                    + "AND (dl.linkType = :linkType or dl.linkType =:reverseLinkType)")
    void deleteByContact_IdAndEntitySummary_IdAndLinkTypeOrReverseLinkType(
            @Param("contactId") Long contactId,
            @Param("entitySummaryId") Long entitySummaryId,
            @Param("linkType") String linkType,
            @Param("reverseLinkType") String reverseLinkType);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.fundRaising.id = :fundRaisingId "
                    + "AND dl.entitySummary.id = :entitySummaryId "
                    + "AND dl.linkType = :linkType "
                    + "AND dl.linkSubType = :linkSubType")
    void deleteByFundRaising_IdAndEntitySummary_IdAndLinkTypeAndLinkSubType(
            @Param("fundRaisingId") Long fundRaisingId,
            @Param("entitySummaryId") Long entitySummaryId,
            @Param("linkType") String linkType,
            @Param("linkSubType") String linkSubType);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.user.id = :userId "
                    + "AND dl.entitySummary.id = :entitySummaryId "
                    + "AND dl.linkType = :linkType")
    void deleteByUser_IdAndEntitySummary_IdAndLinkType(
            @Param("userId") Long userId,
            @Param("entitySummaryId") Long entitySummaryId,
            @Param("linkType") String linkType);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.company.id = :companyId "
                    + "AND dl.entitySummary.id = :entitySummaryId "
                    + "AND dl.linkType = :linkType")
    void deleteByCompany_IdAndEntitySummary_IdAndLinkType(
            @Param("companyId") Long companyId,
            @Param("entitySummaryId") Long entitySummaryId,
            @Param("linkType") String linkType);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.fund.id = :fundId "
                    + "AND dl.entitySummary.id = :entitySummaryId "
                    + "AND dl.linkType = :linkType")
    void deleteByFund_IdAndEntitySummary_IdAndLinkType(
            @Param("fundId") Long fundId,
            @Param("entitySummaryId") Long entitySummaryId,
            @Param("linkType") String linkType);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.investor.id = :investorId "
                    + "AND dl.entitySummary.id = :entitySummaryId "
                    + "AND dl.linkType = :linkType")
    void deleteByInvestor_IdAndEntitySummary_IdAndLinkType(
            @Param("investorId") Long investorId,
            @Param("entitySummaryId") Long entitySummaryId,
            @Param("linkType") String linkType);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.investor.id = :investorId "
                    + "AND dl.entitySummary.id = :entitySummaryId")
    void deleteByInvestor_IdAndEntitySummary_Id(
            @Param("investorId") Long investorId, @Param("entitySummaryId") Long entitySummaryId);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.investor.id = :investorId "
                    + "AND dl.entitySummary.id in :entitySummaryIds")
    void deleteByInvestor_IdAndEntitySummary_Ids(
            @Param("investorId") Long investorId, @Param("entitySummaryIds") List<Long> entitySummaryIds);

    DynamicLink findByEntitySummary_IdAndContact_IdAndLinkTypeAndLinkSubTypeAndTypeIdentifier(
            Long contactId, Long companyId, String linkType, String linkSubType, String typeIdentifier);

    DynamicLink findByEntitySummary_IdAndCompany_IdAndLinkTypeAndLinkSubTypeAndTypeIdentifier(
            Long contactId, Long companyId, String linkType, String linkedSubType, String typeIdentifier);

    DynamicLink findByEntitySummary_IdAndInvestor_IdAndLinkTypeAndLinkSubTypeAndTypeIdentifier(
            Long contactId,
            Long investorId,
            String linkType,
            String linkedSubType,
            String typeIdentifier);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.contact.id = :contactId "
                    + "AND dl.entitySummary.id = :entitySummaryId "
                    + "AND dl.linkSubType= :linkSubType")
    void deleteByContact_IdAndEntitySummary_IdAndLinkSubType(
            @Param("contactId") Long contactId,
            @Param("entitySummaryId") Long entitySummaryId,
            @Param("linkSubType") String linkSubType);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.company.id = :companyId "
                    + "AND dl.entitySummary.id = :entitySummaryId "
                    + "AND dl.linkSubType= :linkSubType")
    void deleteByCompany_IdAndEntitySummary_IdAndLinkSubType(
            @Param("companyId") Long companyId,
            @Param("entitySummaryId") Long entitySummaryId,
            @Param("linkSubType") String linkSubType);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.fund.id = :fundId "
                    + "AND dl.entitySummary.id = :entitySummaryId "
                    + "AND dl.linkSubType= :linkSubType")
    void deleteByFund_IdAndEntitySummary_IdAndLinkSubType(
            @Param("fundId") Long fundId,
            @Param("entitySummaryId") Long entitySummaryId,
            @Param("linkSubType") String linkSubType);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.investor.id = :investorId "
                    + "AND dl.entitySummary.id = :entitySummaryId "
                    + "AND dl.linkSubType= :linkSubType")
    void deleteByInvestor_IdAndEntitySummary_IdAndLinkSubType(
            @Param("investorId") Long investorId,
            @Param("entitySummaryId") Long entitySummaryId,
            @Param("linkSubType") String linkSubType);

    @Query(
            "select dl.linkType as linkType, dl.linkSubType as linkSubType from DynamicLink dl "
                    + "where dl.entitySummary.type='CONTACT'"
                    + "  group by dl.linkType , dl.linkSubType")
    List<Tuple> findAllLinkType();

    DynamicLink findByEntitySummary_IdAndUser_IdAndLinkTypeAndTypeIdentifier(
            Long contactId, Long userId, String linkType, String typeIdentifier);

    @Query(
            "SELECT dl FROM DynamicLink dl "
                    + "WHERE dl.entitySummary.id = :summaryId AND dl.relationRelated = false")
    List<DynamicLink> findAllByEntitySummary_IdAndRelationRelated(@Param("summaryId") Long summaryId);

    void deleteById(Long id);

    @Query("delete from DynamicLink where id=:id")
    @Modifying
    void customDeleteById(Long id);

    DynamicLink findByEntitySummary_IdAndFundRaising_IdAndLinkTypeAndTypeIdentifier(
            Long sumId, Long fundRaisingId, String linkType, String typeIdentifier);

    @Query("SELECT dl FROM DynamicLink dl " + "WHERE dl.entitySummary.id = :summaryId")
    List<DynamicLink> findAllByEntitySummary_Id(@Param("summaryId") Long summaryId);

    List<DynamicLink> deleteAllByEntitySummary_Id(Long summaryId);

    List<DynamicLink> deleteAllByFund_Id(Long fundId);

    List<DynamicLink> findByFundContacts_IdAndTypeIdentifier(
            Long fundContactsId, String typeIdentifier);

    List<DynamicLink> deleteAllByFundContacts_Id(Long fundContactsId);

    List<DynamicLink> deleteAllByTypeIdentifierIn(List<String> typeIdentifiers);

    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.fundRaising.id = :fundRaisingId")
    void deleteByFundRaising_Id(@Param("fundRaisingId") Long fundRaisingId);

    @Query("select d.id from DynamicLink as d")
    List<Long> findAll_Id();

    @Query("select d from DynamicLink as d where d.id=:id")
    DynamicLink customFindById(Long id);

    void deleteByDeal_Id(Long id);


    @Transactional
    @Modifying
    @Query(
            "UPDATE DynamicLink dl SET dl.user.id = :delegateOwnerId, "
                    + "dl.entityName = (SELECT u.name FROM AfricinvestEntitySummary u WHERE u.id = :delegateOwnerId) "
                    + "WHERE dl.user.id = :originalOwnerId "
                    + "AND dl.entitySummary.id IN (:entitySummaryIds) "
                    + "AND dl.linkType = :linkType")
    void updateByUser_IdAndEntitySummary_IdAndLinkType(
            @Param("originalOwnerId") Long originalOwnerId,
            @Param("delegateOwnerId") Long delegateOwnerId,
            @Param("entitySummaryIds") Set<Long> entitySummaryIds,
            @Param("linkType") String linkType);


    @Transactional
    @Modifying
    @Query(
            "DELETE FROM DynamicLink dl "
                    + "WHERE dl.user.id = :userId "
                    + "AND dl.linkType = :linkType")
    void deleteByUser_IdLinkType(
            @Param("userId") Long userId,
            @Param("linkType") String linkType);

}
