package com.africinvest.erp.service.impl.Investor;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.domain.formBuilder.SingularValue;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.investor.BenificialOwner;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.investor.KYCInvestor;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.BenificialOwnerDto;
import com.africinvest.erp.dto.investor.KYCInvestorDto;
import com.africinvest.erp.enumerations.CustomFieldTypeEnum;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.erp.repository.investor.BenificialOwnerRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.investor.KYCInvestorRepository;
import com.africinvest.erp.service.Investor.IInvestorVehicleProfileService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.impl.formBuilder.SubmittedFormServiceImpl;
import com.africinvest.utils.constants.DocumentSections;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.history.Revision;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvestorVehicleProfileServiceImpl implements IInvestorVehicleProfileService {

  public static final String VEHICLE = "VEHICLE";
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final InvestorVehicleRepository investorVehicleRepository;
  private final KYCInvestorRepository kycInvestorRepository;
  private final BenificialOwnerRepository benificialOwnerRepository;
  private final InvestorMapper investorMapper;
  private final DocumentMapper documentMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final SubmittedFormServiceImpl submittedFormService;
  private final IDocumentService documentService;
  private final DocumentRepository documentRepository;
  private final DocumentSourceRepository documentSourceRepository;

  @Override
  public KYCInvestorDto saveKYCInvestorVehicle(KYCInvestorDto dto, Long investorVehicleId) {
    {
      InvestorVehicle investorVehicle = investorVehicleRepository.findById(investorVehicleId)
          .orElse(null);
      investorVehicle.setAuditField(!investorVehicle.getAuditField());
      KYCInvestor kycInvestor = investorMapper.kycInvestorDtoToKYCInvestor(dto);
      kycInvestor.setInvestorVehicle(investorVehicle);
      kycInvestor = kycInvestorRepository.save(kycInvestor);
      DocumentSource documentSource = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName(VEHICLE,
          DocumentSections.Investor.KYC);

      // Save Submitted Form :
      if (dto.getSubmittedForm() != null) {
        SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(
            dto.getSubmittedForm());
        kycInvestor.setSubmittedForm(submittedForm);

        List<Long> documentIds = this.getCustomDynamicSectionDocsIds(submittedForm);
        List<Document> documents = documentRepository.findByIdIn(documentIds);
        documents.forEach(document -> {
          if (documentSource != null) {
            document.setDocumentSource(documentSource);
          }
        });
        documentRepository.saveAll(documents);
      }

      // save documents
      kycInvestor.getDocuments().clear();
      if (dto.getDocuments() != null) {
        List<Document> documents = new ArrayList<>();
        Document document;
        for (DocumentDto documentDto : dto.getDocuments()) {
          document = documentMapper.documentDtoToDocument(documentDto);
          documentService.removeStagingTagFromDocument(document);
          if (documentSource != null) {
            document.setDocumentSource(documentSource);
          }
          documentRepository.saveAll(documents);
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
  }

  private List<Long> getCustomDynamicSectionDocsIds(SubmittedForm submittedForm) {
    List<Long> documentIds = new ArrayList<>();
    for (CustomFieldValue customFieldValue : submittedForm.getCustomFieldValues()) {
      CustomField customField = customFieldValue.getCustomField();
      List<SingularValue> values = customFieldValue.getValues();
      if (customField != null && customField.getFieldType() != null && customField.getFieldType() == CustomFieldTypeEnum.file
          && !values.isEmpty()) {
        for (SingularValue singularValue : values) {
          String jsonString = singularValue.getValue();
          if (jsonString != null && !jsonString.isEmpty()) {
            documentIds.addAll(this.extractDocumentIds(jsonString));
          }
        }
      }
    }

    return documentIds;
  }

  private List<Long> extractDocumentIds(String jsonString) {
    try {
      ObjectMapper objectMapper = new ObjectMapper();
      JsonNode rootNode = objectMapper.readTree(jsonString);
      List<Long> documentIds = new ArrayList<>();
      for (JsonNode document : rootNode) {
        documentIds.add(document.get("id").asLong());
      }
      return documentIds;
    } catch (Exception e) {
      logger.error("An error occurred", e);
      return new ArrayList<>();
    }
  }

  @Override
  @Transactional
  public KYCInvestorDto getKYCInvestorVehicle(Long investorId, Integer revisionNumber) {
    InvestorVehicle investorVehicle = investorVehicleRepository.findById(investorId).orElse(null);
    return findKYCInvestorVEHICLEFromRepository(investorVehicle, revisionNumber);
  }

  private KYCInvestorDto findKYCInvestorVEHICLEFromRepository(InvestorVehicle investorVehicle,
      Integer revisionNumber) {
    KYCInvestor kycInvestor = kycInvestorRepository.findByInvestorVehicle(investorVehicle.getId());
    if (revisionNumber != null) {
      Revision<Integer, KYCInvestor> revision = kycInvestorRepository.findRevision(
          kycInvestor.getId(), revisionNumber).orElse(null);
      if (revision != null) {
        kycInvestor = revision.getEntity();
      } else {
        kycInvestor = new KYCInvestor();
      }
    }
    return investorMapper.kycInvestorToKYCInvestorDto(kycInvestor);
  }


}
