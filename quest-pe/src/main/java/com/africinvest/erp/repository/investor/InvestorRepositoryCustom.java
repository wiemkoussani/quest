package com.africinvest.erp.repository.investor;

import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.investor.KYCInvestor;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InvestorRepositoryCustom {

  public ResultListWrapper<Investor> findInvestorCustomFilter(List<String> institutionNames,
      List<String> categories,
      List<String> adress, List<String> about, List<Long> countries, Pageable pageable);

  public ResultListWrapper<Investor> findGlobalSearchInvestorByName(String word,
      AIUser currentUser);

  public Page getRemovedInvestors(int page, int itemPerPage);

  KYCInvestor getRemovedKYCInvestor(Long id, Integer revisionNumber);

  List<InvestorVehicle> getRemovedVehicles(Long investorId);

  Investor findInvestorAtSpecificRevision(Long investorId, Integer revisionId);

  List<InvestorVehicle> findInvestorVehiclesAtSpecificRevision(Long investorId,
      Integer revisionNumber, int page, int itemPerPage);

  Long countInvestorVehiclesAtSpecificRevision(
      Long parentEntityId, Integer revisionId);

  List<BankAccount> findInvestorBankAccountsAtSpecificRevision(List<Long> investorIds,
      Integer revisionNumber, int page, int itemPerPage);

  Long countInvestorBankAccountsAtSpecificRevision(
      Long parentEntityId, Integer revisionId);

  Long countInvestorFundContactsAtSpecificRevision(
      Long parentEntityId, Integer revisionId);

  List<FundContacts> findInvestorFundContactsAtSpecificRevision(Long investorId,
      Integer revisionNumber, int page, int itemPerPage);

  List<FundContacts> findInvestorVehicleFundContactsAtSpecificRevision(Long investorVehicleId,
      Integer revisionNumber, int page, int itemPerPage);
}
