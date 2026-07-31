package com.africinvest.erp.service.impl.Investor;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.investor.BenificialOwner;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.KYCInvestor;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.BenificialOwnerDto;
import com.africinvest.erp.dto.investor.KYCInvestorDto;
import com.africinvest.erp.exception.InvestorNotFoundException;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.investor.BenificialOwnerRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.KYCInvestorRepository;
import com.africinvest.erp.service.Investor.IInvestorProfileService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvestorProfileServiceImpl implements IInvestorProfileService {

  private final InvestorRepository investorRepository;

  private final BenificialOwnerRepository benificialOwnerRepository;

  private final InvestorMapper investorMapper;

  private final DocumentRepository documentRepository;

  private final KYCInvestorRepository kycInvestorRepository;

  private final ISubmittedFormService submittedFormService;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  private final DocumentMapper documentMapper;

  private final IDocumentService documentService;


  @Override
  public KYCInvestorDto saveKYCInvestor(KYCInvestorDto dto, Long investorId)
      throws InvestorNotFoundException {
    Investor investor = investorRepository.findById(investorId).orElse(null);
    if (investor == null) {
      throw new InvestorNotFoundException();
    }
    investor.setAuditField(!investor.getAuditField());
    investorRepository.save(investor);
    KYCInvestor kycInvestor = investorMapper.kycInvestorDtoToKYCInvestor(dto);
    kycInvestor.setInvestor(investor);
    kycInvestor = kycInvestorRepository.save(kycInvestor);

    // Save Submitted Form :
    if (dto.getSubmittedForm() != null) {
      SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(
          dto.getSubmittedForm());
      kycInvestor.setSubmittedForm(submittedForm);
    }

    // save documents
    kycInvestor.getDocuments().clear();
    if (dto.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      Document document;
      for (DocumentDto documentDto : dto.getDocuments()) {
        document = documentMapper.documentDtoToDocument(documentDto);
        documentService.removeStagingTagFromDocument(document);
        documents.add(document);
      }
      kycInvestor.getDocuments().addAll(documents);

    }
    // save Benificial Owners
    kycInvestor.getBenificialOwners().clear();
    List<BenificialOwner> benificialOwners = new ArrayList<>();
    for (BenificialOwnerDto owner : dto.getBenificialOwners()) {
      BenificialOwner benificialOwner = new BenificialOwner();
      if (owner.getId() != null) {
        benificialOwner.setId(owner.getId());
      }
      if (owner.getUsPerson() != null) {
        benificialOwner.setUsPerson(owner.getUsPerson());
      }
      if (owner.getName() != null) {
        benificialOwner.setName(
            africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(owner.getName()));
      }
      if (owner.getOwned() != null) {
        benificialOwner.setOwned(owner.getOwned());
      }
      benificialOwner.setKycInvestor(kycInvestor);
      benificialOwners.add(benificialOwner);
    }
    benificialOwnerRepository.saveAll(benificialOwners);
    kycInvestor = kycInvestorRepository.save(kycInvestor);
    return investorMapper.kycInvestorToKYCInvestorDto(kycInvestor);
  }

  @Override
  public KYCInvestorDto saveKYCOwners(KYCInvestorDto dto, Long investorId)
      throws InvestorNotFoundException {
    Investor investor = investorRepository.findById(investorId).orElse(null);
    if (investor == null) {
      throw new InvestorNotFoundException();
    }
    investor.setAuditField(!investor.getAuditField());
    investorRepository.save(investor);
    KYCInvestor kycInvestor = investorMapper.kycInvestorDtoToKYCInvestor(dto);
    kycInvestor.setInvestor(investor);
    kycInvestor = kycInvestorRepository.save(kycInvestor);

    // save Benificial Owners
    kycInvestor.getBenificialOwners().clear();
    List<BenificialOwner> benificialOwners = new ArrayList<>();
    for (BenificialOwnerDto owner : dto.getBenificialOwners()) {
      BenificialOwner benificialOwner = new BenificialOwner();
      if (owner.getId() != null) {
        benificialOwner.setId(owner.getId());
      }
      if (owner.getUsPerson() != null) {
        benificialOwner.setUsPerson(owner.getUsPerson());
      }
      if (owner.getName() != null) {
        benificialOwner.setName(
            africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(owner.getName()));
      }
      if (owner.getOwned() != null) {
        benificialOwner.setOwned(owner.getOwned());
      }
      benificialOwner.setKycInvestor(kycInvestor);
      benificialOwners.add(benificialOwner);
    }
    benificialOwnerRepository.saveAll(benificialOwners);
    kycInvestor = kycInvestorRepository.save(kycInvestor);
    return investorMapper.kycInvestorToKYCInvestorDto(kycInvestor);
  }

  @Override
  public void deleteKYCOwners(Long investorOwnerId) {
    benificialOwnerRepository.deleteById(investorOwnerId);
  }


  @Override
  @Transactional
  public void deleteKYCDocument(Long investorId, Long documentId) throws InvestorNotFoundException {
    Investor investor = investorRepository.findById(investorId).orElse(null);
    if (investor == null) {
      throw new InvestorNotFoundException();
    }
    Document document = documentRepository.findById(documentId).orElse(null);
    investor.getDocuments().remove(document);
    investorRepository.save(investor);
    documentRepository.deleteById(documentId);
  }


}
