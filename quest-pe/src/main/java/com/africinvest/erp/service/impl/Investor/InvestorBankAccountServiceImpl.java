package com.africinvest.erp.service.impl.Investor;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.investor.BankAccountModelDTO;
import com.africinvest.erp.converters.mappers.BankAccountMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.repository.investor.BankAccountRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.specification.BankAccountSpecification;
import com.africinvest.erp.service.Investor.IInvestorBankAccountService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.document.IDocumentService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvestorBankAccountServiceImpl implements IInvestorBankAccountService {


  private final InvestorRepository investorRepository;
  private final InvestorVehicleRepository investorVehicleRepository;

  private final BankAccountRepository bankRepository;

  private final FundRaisingRepository fundRaisingRepository;

  private final BankAccountMapper bankAccountMapper;

  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  private final IDocumentService documentService;

  @Override
  @Transactional
  public ResultListWrapper<BankAccountDto> getBankAccountByInvestorId(Long investorId,
      Integer revisionId, int page,
      int itemPerPage) {
    List<Long> investorsIds = new ArrayList<>();
    investorsIds.add(investorId);
    investorsIds.addAll(investorVehicleRepository.findVehiclesByInvestor(investorId).stream().map(InvestorVehicle::getId).toList());
    List<BankAccount> accounts = findBankAccountsByInvestorFromRepository(investorsIds, revisionId,
        page, itemPerPage);
    List<BankAccountDto> dto = new ArrayList<>();
    for (BankAccount account : accounts) {
      dto.add(bankAccountMapper.bankAccountToBankAccountDto(account));
    }
    Long count = countBankAccounts(investorId, revisionId);
    return new ResultListWrapper<>(count, dto);
  }

  @Transactional
  @Override
  public List<BankAccountModelDTO> getBankAccountByInvestorIdModel(Long investorId) {
    List<Long> investorsIds = new ArrayList<>();
    investorsIds.add(investorId);
    investorsIds.addAll(investorVehicleRepository.findVehiclesByInvestor(investorId).stream().map(InvestorVehicle::getId).toList());
    List<BankAccount> accounts = findBankAccountsByInvestorFromRepository(investorsIds, null,
            1, Integer.MAX_VALUE);
    return accounts.stream()
            .map(bankAccountMapper::bankAccountToBankAccountModelDto)
            .toList();
  }

  @Override
  @Transactional
  public BankAccountDto saveBankAccount(Long investorId, BankAccountDto bank) {
    Investor investor = investorRepository.findById(investorId).orElse(null);
    if (investor != null) {
      investor.setAuditField(!investor.getAuditField());
    }
    BankAccount bankAccount = bankAccountMapper.bankAccountDtoToBankAccount(bank);
    bankAccount.setInvestor(investor);
    FundRaising fundRaising = fundRaisingRepository.findById(bankAccount.getFundRaising().getId())
        .orElse(null);
    fundRaising.getBankAccount().add(bankAccount);
    FundRaising savedFundRaising = fundRaisingRepository.save(fundRaising);
    bankAccount.setFundRaising(savedFundRaising);
    if (bankAccount.getId() == null) {
      bankAccount.setCreationDate(new Date());
    } else {
      BankAccount originalAccount = bankRepository.findById(bank.getId()).orElse(null);
      bankAccount.setCreationDate(originalAccount.getCreationDate());
    }
    documentService.removeStagingTagFromDocuments(bankAccount.getDocuments());
    bankAccount = bankRepository.save(bankAccount);
    return bankAccountMapper.bankAccountToBankAccountDto(bankAccount);
  }

  List<BankAccount> findBankAccountsByInvestorFromRepository(List<Long> investorsIds, Integer revisionId,
      int page,
      int itemPerPage) {
    if (revisionId == null) {
      Specification<BankAccount> specification = getBankAccountSpecification(investorsIds);
      return bankRepository
          .findAll(specification, PageRequest.of(page - 1, itemPerPage))
          .getContent();
    } else {
      return investorRepository.findInvestorBankAccountsAtSpecificRevision(investorsIds, revisionId,
          page,
          itemPerPage);
    }
  }

  private Specification<BankAccount> getBankAccountSpecification(List<Long> investorsIds) {
    BankAccountSpecification bankAccountSpecification = new BankAccountSpecification(investorsIds);
    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<BankAccount> specification =
        Specification.where(
            new EntitySpecification<>(bankAccountSpecification, specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getBankAccountSpecification());
    return specification;
  }

  Long countBankAccounts(Long investorId, Integer revisionId) {
    if (revisionId == null) {
      return bankRepository.countBankAccountByInvestor(investorId);
    } else {
      return investorRepository.countInvestorBankAccountsAtSpecificRevision(investorId, revisionId);
    }
  }

  @Override
  public boolean deleteBankAccount(Long bankAccountId) {
    try {
      bankRepository.deleteById(bankAccountId);
    } catch (Exception e) {
      return false;
    }
    return true;
  }
}
