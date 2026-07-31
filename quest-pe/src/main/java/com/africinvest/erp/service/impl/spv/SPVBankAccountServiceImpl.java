package com.africinvest.erp.service.impl.spv;

import com.africinvest.erp.converters.mappers.BankAccountMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.investor.BankAccountRepository;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.spv.ISPVBankAccountService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SPVBankAccountServiceImpl implements ISPVBankAccountService {

  private final BankAccountRepository bankAccountRepository;
  private final BankAccountMapper bankAccountMapper;
  private final DocumentMapper documentMapper;
  private final SPVRepository spvRepository;
  private final IDocumentService documentService;

  @Override
  public BankAccountDto saveSpvBankAccount(BankAccountDto bankAccountDto) {
    BankAccount bankAccount = bankAccountMapper.bankAccountDtoToBankAccount(bankAccountDto);
    if (bankAccount.getId() == null) {
      bankAccount.setCreationDate(new Date());
    } else {
      BankAccount originalAccount = bankAccountRepository.findById(bankAccountDto.getId())
          .orElse(null);
      bankAccount.setCreationDate(originalAccount.getCreationDate());
    }
    bankAccount = bankAccountRepository.save(bankAccount);
    if (bankAccountDto.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      Document document;
      bankAccount.getDocuments().clear();
      for (DocumentDto documentDto : bankAccountDto.getDocuments()) {
        document = documentMapper.documentDtoToDocument(documentDto);
        documentService.removeStagingTagFromDocument(document);
        documents.add(document);
      }
      bankAccount.getDocuments().addAll(documents);
      bankAccount = bankAccountRepository.save(bankAccount);
    }
    return bankAccountMapper.bankAccountToBankAccountDto(bankAccount);
  }

  @Override
  public List<BankAccountDto> getSpvBankAccounts(Long id) {
    List<BankAccountDto> bankAccounts = new ArrayList<>();
    SPV spv = spvRepository.findById(id).orElse(null);
    for (BankAccount bankAccount : spv.getBankAccounts()) {
      bankAccounts.add(bankAccountMapper.bankAccountToBankAccountDto(bankAccount));
    }
    return bankAccounts;
  }

  @Override
  public void deleteBankAccount(Long id) {
    bankAccountRepository.deleteById(id);
  }
}
