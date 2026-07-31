package com.africinvest.erp.repository.investor;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import java.util.List;
import java.util.Set;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface InvestorVehicleRepository extends GenericDeleteRepository<InvestorVehicle, Long>, JpaSpecificationExecutor<InvestorVehicle>,
    RevisionRepository<InvestorVehicle, Long, Integer> {

  @Query("select distinct vehicle from InvestorVehicle as vehicle left join vehicle.parentInvestor as investor where investor.id = ?1 order By vehicle.creationDate desc NULLS LAST")
  public Page<InvestorVehicle> findVehicleByInvestor(Long investorId, Pageable pageable);

  @Query("select distinct vehicle from InvestorVehicle as vehicle left join vehicle.parentInvestor as investor where investor.id = ?1 order By vehicle.creationDate desc NULLS LAST")
  public List<InvestorVehicle> findVehiclesByInvestor(Long investorId);

  @Query("select distinct count(vehicle) from InvestorVehicle as vehicle left join vehicle.parentInvestor as investor where investor.id = ?1")
  public Long countVehicleByInvestor(Long investorId);

  public void deleteByParentInvestor(Investor investor);

  List<InvestorVehicle> findByIdIn(List<Long> ids);

  @Query("select v from InvestorVehicle v where lower(v.name) like lower(concat('%', ?1, '%'))")
  List<InvestorVehicle> findByNameContainingIgnoreCase(String name);

  public Long countByNameAndParentInvestorId(String word, Long parentInvestorId);

  public List<InvestorVehicle> findAll();

  @Modifying
  @NativeQuery("UPDATE investor_vehicle SET auditField = CASE WHEN auditField IS NULL THEN true WHEN auditField = true THEN false ELSE true END WHERE id = ?1")
  void toggleAuditField(Long id);

  @Query("SELECT DISTINCT kyci.investorVehicle FROM KYCInvestor kyci " +
      "JOIN kyci.documents d " +
      "WHERE d.id = :documentId")
  Set<InvestorVehicle> findInvestorVehicleByKycInvestorDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT i FROM InvestorVehicle i " +
      "JOIN i.kycInvestor k " +
      "JOIN k.submittedForm sf " +
      "WHERE sf.id = :submittedFormId")
  List<InvestorVehicle> findInvestorsVehiclesKycBySubmittedFormId(@Param("submittedFormId") Long submittedFormId);

  @Query("SELECT DISTINCT iv FROM InvestorVehicle iv " +
      "JOIN iv.bankAccounts ba " +
      "JOIN ba.documents d " +
      "WHERE d.id = :documentId")
  List<InvestorVehicle> findInvestorVehiclesBankAccountByDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT iv FROM Activity a " +
      "JOIN a.documents doc " +
      "JOIN a.relatedTo aes " +
      "JOIN InvestorVehicle iv ON aes.id = iv.parentInvestor.id " +
      "WHERE doc.id = :documentId AND a.fundRaising IS TRUE")
  List<InvestorVehicle> findInvestorVehiclesByFundraisingDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT DISTINCT i FROM FollowUp fu " +
      "JOIN fu.documents d " +
      "JOIN fu.relatedTo aes " +
      "JOIN InvestorVehicle i ON aes.id = i.id " +
      "WHERE d.id = :documentId")
  List<Investor> findVehiclesByFollowUpDocumentId(@Param("documentId") Long documentId);

  @Query("SELECT i FROM Activity a " +
      "JOIN a.documents doc " +
      "JOIN a.relatedTo aes " +
      "JOIN InvestorVehicle i ON aes.id = i.id " +
      "WHERE doc.id = :documentId ")
  List<Investor> findVehiclesByActivityDocumentId(@Param("documentId") Long documentId);
}
