package com.africinvest.erp.service.impl.Fund;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.BankAccountMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.dto.investor.BankAccountGridDto;
import com.africinvest.erp.repository.investor.BankAccountRepository;
import com.africinvest.erp.repository.specification.BankAccountSpecification;
import com.africinvest.erp.service.Fund.IFundBankAccountService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FundBankAccountServiceImpl implements IFundBankAccountService {


  private final BankAccountRepository bankAccountRepository;
  private final BankAccountMapper bankAccountMapper;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  @Override
  public ResultListWrapper<BankAccountGridDto> getAllBankAccounts(int page, int pageSize) {
    List<BankAccountGridDto> result = new ArrayList<>();
    Specification<BankAccount> specification = getBankAccountSpecification(new ArrayList<>());
    List<BankAccount> accounts = bankAccountRepository
        .findAll(specification, PageRequest.of(page - 1, pageSize)).getContent();
    for (BankAccount bankAccount : accounts) {
      result.add(bankAccountMapper.bankAccountToBankAccountGridDto(bankAccount));
    }
    long count = bankAccountRepository.count();
    return new ResultListWrapper<>(count, result);
  }

  @Override
  public BankAccountDto saveBankAccount(BankAccountDto bankAccountDto) {
    BankAccount bankAccount = bankAccountMapper.bankAccountDtoToBankAccount(bankAccountDto);
    bankAccount = bankAccountRepository.save(bankAccount);
    return bankAccountMapper.bankAccountToBankAccountDto(bankAccount);
  }

  @Override
  public List<BankAccountDto> getAllBankAccounts() {
    List<BankAccountDto> accountDtos = new ArrayList<>();
    List<BankAccount> bankAccountList = bankAccountRepository.findAll();
    for (BankAccount bankAccount : bankAccountList) {
      accountDtos.add(bankAccountMapper.bankAccountToBankAccountDto(bankAccount));
    }
    return accountDtos;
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
}
