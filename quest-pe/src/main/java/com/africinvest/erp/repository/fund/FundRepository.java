package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.FundStatusParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Date;
import java.util.List;
import java.util.Set;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FundRepository extends GenericDeleteRepository<Fund, Long>, FundRepositoryCustom,
    JpaSpecificationExecutor<Fund>, RevisionRepository<Fund, Long, Integer> {

  Fund getById(Long id);

  @Override
  boolean existsById(Long id);

  @EntityGraph(attributePaths = {"fundRegion"}, type = EntityGraphType.LOAD)
  List<Fund> findAll();

  public List<Fund> findByOrderByCreationDateDesc();

  @Query("select distinct fund from Fund as fund where fund.name LIKE %?1%  or fund.shortName LIKE %?1% ")
  public List<Fund> findByWordSearch(String word);

  @Query("select distinct fund from Fund as fund where fund.name LIKE %?1%  or fund.shortName LIKE %?1% ")
  public List<Fund> findParcialByWordSearch(String word, Pageable pageable);

  @Query("select distinct fund.id from Fund as fund where fund.name = ?1")
  public List<Long> findFunds(String relatedTo);

  @Query("select distinct fund from Fund as fund where fund not in (select distinct deal.firstInvestment.investmentEntity from Deal as deal inner join deal.company as company where company.id = ?1)")
  public List<Fund> findNotInvestedFund(Long companyId);

  public List<Fund> findByShortName(String shortname);

  @Query("select distinct fund from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id=?1 order by firstClosingDate DESC ")
  public List<Fund> findFundsByInvestor(Long investorId);

  @Query("select distinct fund from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id=?1")
  public List<Fund> findFundsByInvestorId(Long investorId);

  @Query("select distinct count(fund) from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id=?1")
  public Long countFundsByInvestor(Long investorId);

  @Query("select distinct fund from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id=?2 AND (fund.name LIKE %?1% or fund.shortName LIKE %?1%)")
  public List<Fund> findByWordByInvestor(String word, Long investorId);

  public List<Fund> findFundsByFundStatusParameterDisplayedInDealSnapshotIsTrue();

  @Query(
      "select distinct fund from Fund as fund left join fund.dynamicTeam.teamMembers as teamMemberInstance where "
          + "teamMemberInstance.concreteUser = ?1 and ((fund.firstClosingDate >= ?2 and fund.firstClosingDate <= ?3) "
          + "or (fund.lastClosingDate >= ?2 and fund.lastClosingDate <= ?3) "
          + "or (fund.endOfCommitmentPeriodDate >= ?2 and fund.endOfCommitmentPeriodDate <= ?3) "
          + "or (fund.endOfFollowonPeriodDate >= ?2 and fund.endOfFollowonPeriodDate <= ?3) "
          + "or (fund.fundTermDate >= ?2 and fund.fundTermDate <= ?3))")
  List<Fund> findUserFundDatesBetweenDates(AIUser user, Date startDate, Date endDate);

  @Query("select count(fund) from Fund as fund where fund.fundStatus.id =?1 ")
  Long getFundPerStatus(Long ParameterId);

  @Modifying
  @NativeQuery("delete from FUND_ACCOMPOSITION where FUND_ID= ?1")
  public void deleteFundACComposition(Long fundId);

  @Modifying
  @NativeQuery("delete from FUND_ICCOMPOSITION where FUND_ID= ?1")
  public void deleteFundICComposition(Long fundId);

  @Modifying
  @NativeQuery("delete from FUND_KEYPERSON where FUND_ID= ?1")
  public void deleteFundKeyPerson(Long fundId);

  @Modifying
  @NativeQuery("delete from FUND_LEGALREPRESENTATIVE where FUND_ID= ?1")
  public void deleteFundLegalRepresentatives(Long fundId);

  @Modifying
  @NativeQuery("delete from FUND_MANAGEMENTCOMPANY where FUND_ID= ?1")
  public void deleteFundManagementCompany(Long fundId);

  @Modifying
  @NativeQuery("delete from COMPANY_PROFILE_FUNDS where FUND_ID= ?1")
  void deleteCompanyProfileFunds(Long fundId);

  @Modifying
  @NativeQuery("delete from EVENT_FUND where FUND_ID= ?1")
  public void deleteFundEvent(Long fundId);

  public List<Fund> findByGlobalTrue();

  List<Fund> findByLegalRepresentativeContains(AfricinvestEntity user);

  List<Fund> findByKeyPersonContains(AfricinvestEntity user);

  List<Fund> findByAcCompositionContains(AfricinvestEntity user);

  List<Fund> findByManagementCompanyContains(AfricinvestEntity user);

  List<Fund> findByIcCompositionContains(AfricinvestEntity user);

  Long countByShortName(String shortname);

  Long countByName(String name);

  @Query("select fund FROM Fund as fund where ?1 IN (select lr.id from fund.legalRepresentative lr)")
  List<Fund> getFundsByLegalRepresentativeId(Long id);

  @Query("select fund FROM Fund as fund where ?1 IN (select pa.id from fund.placementAgent pa)")
  List<Fund> getFundsByPlacementAgentId(Long id);

  @Modifying
  @Query("update Fund fund set fund.fundStatusParameter = ?2 where fund.fundStatus = ?1")
  void migrateFundStatusParameter(Parameter oldStatus, FundStatusParameter newStatus);

  @Query("select fund from Fund fund where fund.id  in  ?1")
  List<Fund> findByIds(List<Long> ids);


  @EntityGraph(attributePaths = {"fundRegion"}, type = EntityGraphType.LOAD)
  Page<Fund> findAll(Specification<Fund> spec, Pageable pageable);

  @Modifying
  @Query("UPDATE Fund cls SET cls.auditField = CASE WHEN cls.auditField IS NULL THEN true WHEN cls.auditField = true THEN false ELSE true END WHERE cls.id = ?1")
  void toggleAuditField(Long id);

  @Query("SELECT f.submittedForm FROM Fund f WHERE f.id IN :fundsIds")
  List<SubmittedForm> findSubmittedFormsByFundsIds(@Param("fundsIds") Set<Long> fundsIds);

  @Query("SELECT DISTINCT f FROM FollowUp fu " +
      "JOIN fu.documents d " +
      "JOIN fu.relatedTo aes " +
      "JOIN Fund f ON aes.id = f.id " +
      "WHERE d.id = :documentId")
  List<Fund> findFundsByFollowUpDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT DISTINCT  f FROM Post p " +
      "JOIN p.document doc " +
      "JOIN p.entitySummary aes " +
      "JOIN Fund f ON aes.id = f.id " +
      "WHERE doc.id = :documentId")
  List<Fund> findFundsByPostDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT f FROM Event e " +
      "JOIN e.documents doc " +
      "JOIN e.funds f " +
      "WHERE doc.id = :documentId")
  List<Fund> findFundIdsByEventDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT f FROM Activity a " +
      "JOIN a.documents doc " +
      "JOIN a.relatedTo aes " +
      "JOIN Fund f ON aes.id = f.id " +
      "WHERE doc.id = :documentId AND a.fundRaising IS TRUE")
  List<Fund> findFundIdsByFundRaisingDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT f FROM Activity a " +
      "JOIN a.documents doc " +
      "JOIN a.relatedTo aes " +
      "JOIN Fund f ON aes.id = f.id " +
      "WHERE doc.id = :documentId ")
  List<Fund> findFundIdsByFundActivityDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT f FROM Fund f WHERE f.submittedForm.id = :submittedFormId")
  List<Fund> findBySubmittedFormId(@Param("submittedFormId") Long submittedFormId);

  @Query("""
      SELECT DISTINCT f FROM Fund f
      WHERE EXISTS (
          SELECT 1 FROM FundCashflow fc
          INNER JOIN fc.workings w
          WHERE w.id = :documentId
          AND fc.fund = f
      )
      """)
  List<Fund> findFundsByCashflowDocumentId(@Param("documentId") Long documentId);

  @Query("""
      SELECT DISTINCT f FROM Fund f
      WHERE EXISTS (
          SELECT 1 FROM FundCashflow fc
          INNER JOIN fc.cashflowFieldValues cfv
          WHERE cfv.id = :cashflowFieldValueId
          AND fc.fund = f
      )
      """)
  List<Fund> findFundsByCashflowFieldValueId(@Param("cashflowFieldValueId") Long cashflowFieldValueId);

}
