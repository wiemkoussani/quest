package com.africinvest.erp.repository.investor;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.enumerations.InvestorStatusEnum;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface InvestorRepository
    extends CrudRepository<Investor, Long>,
    InvestorRepositoryCustom,
    JpaSpecificationExecutor<Investor>,
    RevisionRepository<Investor, Long, Integer> {

  public List<Investor> findAll();

  @Query(
      "select new com.africinvest.erp.dto.investor.InvestorDto(investor.id, investor.investorEntity) from Investor as investor where investor.id in ?1")
  public List<InvestorDto> findAllInvestorByIds(List<Long> ids);

  @Override
  public long count();

  public List<Investor> findByDisabledFalseOrderByCreationDateDesc();

  @Query("select i.investorEntity.id from Investor i where i.id = :id")
  Long findInvestorEntityIdById(@Param("id") Long id);

  @Query(
      "select distinct investor from Investor as investor where investor.investorEntity.name LIKE %?1%")
  public List<Investor> findParcialByWordSearch(String word, Pageable pageable);

  @Query(
      "select distinct investor.id from Investor as investor where investor.investorEntity.name = ?1")
  public List<Long> findInvestors(String relatedTo);

  @Query("select distinct investorEntity.name from Investor")
  public List<String> findInstitutionNames();

  @Query("select distinct adress from Investor")
  public List<String> findAdress();

  @Query("select distinct about from Investor")
  public List<String> findAbout();

  public Investor findByInvestorEntityId(Long entityId);

  @Query(
      "select distinct country.id from Investor as investor left join investor.countries as country")
  public List<Long> findCountries();

  @Query(
      "select distinct investor from Investor as investor where investor.investorEntity.name  LIKE %?1%")
  public List<Investor> findByShortName(String shortname);

  public List<Investor> findByStatusOrderByCreationDateDesc(
      InvestorStatusEnum status, Pageable pageable);

  public Long countByStatus(InvestorStatusEnum status);

  @Query("select count(investor) from Investor as investor where investor.investorEntity.id =?1 ")
  public Long verifyInvestorEntityExistence(Long entityId);

  @Query("select count(investor) from Investor as investor where investor.status =?1 ")
  Long getInvestorPerStatus(InvestorStatusEnum ParameterId);

  @Modifying
  @NativeQuery("delete from EVENT_INVESTOR where AFRICINVEST_ENTITY_ID = ?1")
  public void deleteInvestorEvent(Long investorId);

  @Modifying
  @NativeQuery("delete from INVESTOR_ACTIVITIES where INVESTOR_ID = ?1")
  public void deleteInvestorActivities(Long investorId);

  @Modifying
  @NativeQuery("delete from Investor_BankAccount where Investor_id = ?1") //Error
  public void deleteInvestorBankAccount(Long investorId);

  @Modifying
  @NativeQuery("delete from  investor__documents where investor_id = ?1")
  public void deleteInvestorDocument(Long investorId);

  @Modifying
  @NativeQuery("delete from investor__relations where investor_id = ?1")
  public void deleteInvestorRelation(Long investorId);

  @Modifying
  @NativeQuery("delete from Investor_Vehicle where Investor_id = ?1") //Error
  public void deleteInvestorVehicle(Long investorId);

  @Modifying
  @NativeQuery("delete from  ACTIVITIES_RELATEDTO where AFRICINVESTENTITYSUMMARY_ID = ?1")
  public void deleteInvestorActivitiesRelatedTo(Long investorId);

  @Modifying
  @NativeQuery("delete from FUNDRAISING_SOURCE where SOURCE_ID  = ?1")
  public void deleteInvestorFRSource(Long investorId);

  @Modifying
  @NativeQuery("delete from  INVESTOR_COUNTRIES where INVESTOR_ID  = ?1")
  public void deleteInvestorCountries(Long investorId);

  @Modifying
  @NativeQuery("delete from INVESTOR_PLACEMENTAGENT where INVESTOR_ID  = ?1")
  public void deleteInvestorPlacementAgent(Long investorId);

  @Modifying
  @NativeQuery("Update company set parentGroup_id=null  where parentGroup_id = ?1")
  public void updateInvestorCompanyParentGp(Long investorId);

  @Modifying
  @NativeQuery("Update contact set parentGroup_id=null  where parentGroup_id = ?1")
  public void updateInvestorContactParentGp(Long investorId);

  @Modifying
  @NativeQuery("Update deal set seller_id=null  where seller_id = ?1")
  public void updateInvestorDealSeller(Long investorId);

  List<Investor> findAllByDynamicRoleBasedAccessConfigurationIsNull();

  @Query(
      "select count(investor) from Investor as investor where lower(investor.investorEntity.name) = lower(?1)")
  Long countByShortName(String shortName);

  @Query(
      "select count(investor) from Investor as investor where lower(investor.investorEntity.name) = lower(?1)")
  Long countByInstitutionName(String institutionName);

  @Query(
      "select count(investor) from Investor as investor where lower(investor.investorEntity.name) = lower(?1)")
  Long countByName(String institutionName);

  @Query(
      "select distinct investor from Investor as investor where ?1 IN ( select p.id from investor.placementAgent p)")
  List<Investor> getInvestorsByPlacementAgent(Long id);

  List<Investor> findByAdressNotNull();

  List<Investor> findByStatusIsNull();

  @Query("select inv from Investor inv where inv.investorEntity.name like ?1")
  Investor getInvestorByShortName(String shortName);

  @Query("select inv from Investor inv where inv.id  in  ?1")
  List<Investor> findByIds(List<Long> ids);

  @Query("SELECT o.investorEntity.id FROM Investor o where  o.investorEntityType ='COMPANY'")
  List<Long> getRelatedCompaniesIds();

  @Query("select i from Investor i where i.investorEntity.id in ?1")
  public List<Investor> findByInvestorEntityIdIn(Set<Long> entityId);

  @Query(
      "select investor.summary from Investor as investor where investor.investorEntity.id in ?1 ")
  List<AfricinvestEntitySummary> getInvestorsByRelatedEntitiesIds(List<Long> entityIds);

  @Query("SELECT investor.investorEntity FROM Investor investor where  investor.id in ?1")
  List<AfricinvestEntity> getRelatedEntitiesByInvestorIds(List<Long> investorIds);

  public Optional<List<Investor>> findByIdIn(List<Long> idList);

  @Modifying
  @NativeQuery("UPDATE investor SET auditField = CASE WHEN auditField IS NULL THEN true WHEN auditField = true THEN false ELSE true END WHERE id = ?1")
  void toggleAuditField(Long id);

  @Query("SELECT i.submittedForm FROM Investor i WHERE i.id IN :investorsIds")
  List<SubmittedForm> findSubmittedFormsByInvestorsIds(@Param("investorsIds") Set<Long> investorsIds);

  @Query("SELECT DISTINCT kyci.investor FROM KYCInvestor kyci " +
      "JOIN kyci.documents d " +
      "WHERE d.id = :documentId")
  Set<Investor> findInvestorByKycInvestorDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT i FROM BankAccount ba " +
      "JOIN ba.documents doc " +
      "JOIN ba.investor i " +
      "WHERE doc.id = :documentId ")
  List<Investor> findInvestorsByBankAccountDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT i FROM Activity a " +
      "JOIN a.documents doc " +
      "JOIN a.relatedTo aes " +
      "JOIN Investor i ON aes.id = i.id " +
      "WHERE doc.id = :documentId AND a.fundRaising IS TRUE")
  List<Investor> findInvestorsByFundRaisingDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT DISTINCT i FROM FollowUp fu " +
      "JOIN fu.documents d " +
      "JOIN fu.relatedTo aes " +
      "JOIN Investor i ON aes.id = i.id " +
      "WHERE d.id = :documentId")
  List<Investor> findInvestorsByFollowUpDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT i FROM Activity a " +
      "JOIN a.documents doc " +
      "JOIN a.relatedTo aes " +
      "JOIN Investor i ON aes.id = i.id " +
      "WHERE doc.id = :documentId ")
  List<Investor> findInvestorsByActivityDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT c FROM Investor c WHERE c.submittedForm.id = :submittedFormId")
  List<Investor> findBySubmittedFormId(@Param("submittedFormId") Long submittedFormId);

  @Query("SELECT i FROM Investor i " +
      "JOIN i.kycInvestor k " +
      "JOIN k.submittedForm sf " +
      "WHERE sf.id = :submittedFormId")
  List<Investor> findInvestorsKycContactBySubmittedFormId(@Param("submittedFormId") Long submittedFormId);

  @Modifying
  @NativeQuery("""
              delete from investor
              where id = :investorId
          """)
  void deleteByIdNative(@Param("investorId") Long investorId);
}
