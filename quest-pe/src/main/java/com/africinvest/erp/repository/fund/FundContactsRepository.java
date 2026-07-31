package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundContacts;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface FundContactsRepository extends JpaRepository<FundContacts, Long>, GenericDeleteRepository<FundContacts, Long>,
    RevisionRepository<FundContacts, Long, Integer> {

  public List<FundContacts> findAll();

  public List<FundContacts> findByFundIdOrderByCreationDateDesc(Long id, Pageable pageable);

  public Page<FundContacts> findByInvestorId(Long id, Pageable pageable);

  public Page<FundContacts> findByVehicleId(Long id, Pageable pageable);

  public Long countByInvestorId(Long id);

  public Page<FundContacts> findByOrderByCreationDateDesc(Pageable pageable);

  @Query("select count(contact) from FundContacts as contact where contact.fund.id=?1")
  public Long countByFund(Long fundId);

  public void deleteByFund(Fund fund);

  List<FundContacts> findAllByFundId(Long fundId);

  List<FundContacts> findAllByInvestorId(Long investorId);

  List<FundContacts> findAllByFundIdAndInvestorId(Long fundId, Long investorId);

  @Query("SELECT fc FROM FundContacts fc " +
      "WHERE :contactId IN (SELECT c.id FROM fc.acMember c) " +
      "OR :contactId IN (SELECT c.id FROM fc.administration c) " +
      "OR :contactId IN (SELECT c.id FROM fc.capitalCalls c) " +
      "OR :contactId IN (SELECT c.id FROM fc.fundRaising c) " +
      "OR :contactId IN (SELECT c.id FROM fc.legal c) " +
      "OR :contactId IN (SELECT c.id FROM fc.monitoring c) " +
      "OR :contactId IN (SELECT c.id FROM fc.proxyAcMember c) " +
      "OR :contactId IN (SELECT c.id FROM fc.signatory c)")
  List<FundContacts> findFundContactsByContactId(Long contactId);
}
