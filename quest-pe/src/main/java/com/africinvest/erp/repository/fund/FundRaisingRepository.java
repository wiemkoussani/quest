package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface FundRaisingRepository extends CrudRepository<FundRaising, Long>,
    FundRaisingRepositoryCustom, JpaSpecificationExecutor<FundRaising>,
    RevisionRepository<FundRaising, Long, Integer> {

  // public List<FundRaising> findAll(Pageable pageable);

  public List<FundRaising> findAll();

  public List<FundRaising> findByFundNameId(Long id);

  public List<FundRaising> findByFundNameId(Long id, Pageable pageable);

  @Query("select count(fundRaising) from FundRaising as fundRaising where fundRaising.fundName.id = ?1 ")
  public Long countByFundNameId(Long id);

  public Page<FundRaising> findAll(Pageable pageable);

  public List<FundRaising> findByInvestorId(Long id);

  @Query("select distinct fundRaising from FundRaising as fundRaising where fundRaising.investorVehicle.id=?1")
  public List<FundRaising> findByInvestorVehicleId(Long id);

  @Query("select distinct fundName.name from FundRaising")
  public List<String> findFundName();

  @Query("select distinct investor.investorEntity.name from FundRaising")
  public List<String> findInvestors();

  public Page<FundRaising> findByInvestorId(Long id, Pageable pageable);

  public Long countByInvestorId(Long id);

  @Query("select count(fundRaising) from FundRaising as fundRaising where fundRaising.fundName.id = ?1 and fundRaising.investor.id = ?2")
  public Long findExistingFundRaisingFundIdAndInvestorId(Long fundId, Long investorId);

  @Query("select count(fundRaising) from FundRaising as fundRaising where fundRaising.fundName.id = ?1 and fundRaising.investor.id = ?2 and fundRaising.investorVehicle.id = ?3")
  public Long findExistingFundRaisingFundIdInvestorIdAndVehicleId(Long fundId, Long investorId, Long investorVehicleId);

  @Query("select distinct fundRaising from FundRaising as fundRaising where fundRaising.fundName.name LIKE %?1% OR fundRaising.fundName.shortName LIKE %?1% OR fundRaising.investor.investorEntity.name LIKE %?1% ")
  public List<FundRaising> findByWordSearch(String word);

  @Query("select count(fundRaising) from FundRaising as fundRaising where (fundRaising in (?1)) and  (fundRaising.fundRaisingStatus.id = ?2) ")
  public Long countFiltredFundRaisingByStatus(List<FundRaising> fundRaisings, Long parameterId);

  @Modifying
  @NativeQuery("delete from FUNDRAISING_CONTACTS where CONTACT_ID = ?1")
  public void deleteContact(Long contactId);

  public List<FundRaising> findBySourceContains(AIUser user);
}
