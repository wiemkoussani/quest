package com.africinvest.erp.repository.investor;

import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.domain.investor.Investor;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface BankAccountRepository extends GenericDeleteRepository<BankAccount, Long>,
    BankAccountRepositoryCustom, RevisionRepository<BankAccount, Long, Integer> {


  @Query("select distinct count(bank) from BankAccount as bank left join bank.investor as investor where investor.id = ?1")
  public Long countBankAccountByInvestor(Long investorId);

  public List<BankAccount> findAll();

  public Page<BankAccount> findAll(Specification specification, Pageable pageable);

  public void deleteByInvestor(Investor investor);

  void deleteById(Long id);

  @Query("select b from BankAccount b where b.investor.id = ?1")
  List<BankAccount> findByInvestorId(Long investorId);
}
