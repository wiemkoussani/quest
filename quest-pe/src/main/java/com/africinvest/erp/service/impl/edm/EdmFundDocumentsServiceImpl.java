package com.africinvest.erp.service.impl.edm;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.workflow.ProcessArtifactInstanceVersion;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.enumerations.DocumentLinkedToEnum;
import com.africinvest.erp.enumerations.ProcessInstanceArtifactStateEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.rbac.FundDocumentAccessConfigRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.repository.workflow.ProcessInstanceRepository;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.edm.IEdmFundDocumentsService;
import com.africinvest.erp.service.impl.document.DocumentsUtilsService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EdmFundDocumentsServiceImpl implements IEdmFundDocumentsService {

  private final DocumentRepository documentRepository;
  private final FundRepository fundRepository;
  private final FundDocumentAccessConfigRepository fundDocumentAccessConfigRepository;
  private final DocumentsUtilsService documentsUtilsService;
  private final DocumentMapper documentMapper;
  private final ICompanyService companyService;
  private final ProcessInstanceRepository processInstanceRepository;
  private final SessionBean sessionBean;
  private final AIUserRepository aiuserRepository;
  private final DealRepository dealRepository;
  private final RoleRepository roleRepository;
  private final EdmSpecificationProviderImpl edmSpecificationProviderImpl;
  @Value("${application.fileUploadPath}")
  private String uploadPath;

  @Override
  @Transactional
  public ResultListWrapper<DocumentDto> getFundDocumentsByEntity(Long entityId, Integer revisionId) {
    List<Document> documents = findDocumentsFromRepository(entityId, revisionId);
    List<FundDocumentAccessConfig> fundDocumentAccessConfigList = findDocumentAccessConfigFromRepository(
        entityId, revisionId);
    FundDocumentAccessConfig fundDocumentAccessConfig =
        fundDocumentAccessConfigList.size() != 0 ? fundDocumentAccessConfigList.get(0) : null;
    Long count = (long) documents.size();
    return new ResultListWrapper<>(count, documentsUtilsService.getDocumentDtoList(documents, fundDocumentAccessConfig));
  }

  @Override
  @Transactional
  public ResultListWrapper<DocumentDto> getFundDocumentsPageByEntity(DocumentsFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long entityId, Integer revisionId) {

    specificationConfig.setSearchFields(
        Arrays.asList("name", "relatedTo.name", "year", "description", "category.name"));
    if (entityId != null) {
      filter.getEntityIds().add(entityId);
    }
    Specification<Document> specification = Specification.where(
        new EntitySpecification<>(edmSpecificationProviderImpl.getDocumentSpecification(filter), specificationConfig));
    List<Document> documents = documentRepository.findAll(specification);

    List<FundDocumentAccessConfig> fundDocumentAccessConfigList = findDocumentAccessConfigFromRepository(
        entityId, revisionId);
    FundDocumentAccessConfig fundDocumentAccessConfig =
        fundDocumentAccessConfigList.size() != 0 ? fundDocumentAccessConfigList.get(0) : null;
    Long count = (long) documents.size();
    return new ResultListWrapper<>(count, documentsUtilsService.getDocumentDtoList(documents, fundDocumentAccessConfig));
  }

  @Override
  @Transactional
  public ResultListWrapper<DocumentDto> getFundDocumentPage(DocumentsFilterDto filter,
      PageRequest page, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("name", "relatedTo.name", "year", "description", "category.name"));
    Specification<Document> specification = Specification.where(
        new EntitySpecification<Document>(edmSpecificationProviderImpl.getDocumentSpecification(filter), specificationConfig));
    List<Document> documentList = documentRepository.findAll(specification, page).getContent();
    List<DocumentDto> result = new ArrayList<>();
    documentList.forEach(doc -> {
      DocumentDto DocumentDto = documentMapper.documentToDocumentDto(doc);
      result.add(DocumentDto);
    });
    Long count = documentRepository.count(specification);
    return new ResultListWrapper<>(count, result);
  }

  @Override
  public List<DocumentModelDTO> getFundDocumentForModel(){
    DocumentsFilterDto filter = new DocumentsFilterDto();
    filter.setLinkedToEnums(List.of(DocumentLinkedToEnum.FUND));
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC");
    Specification<Document> specification = Specification.where(
            new EntitySpecification<Document>(edmSpecificationProviderImpl.getDocumentSpecification(filter), specificationConfig));
    List<Document> documentList = documentRepository.findAll(specification);
    return documentList.stream().map(documentMapper::documentToDocumentModelDto).toList();
  }

  @Override
  @Transactional
  public ResultListWrapper<DocumentDto> getCompanyDealDocumentsByEntity(Long entityId, boolean isEsgDocument,
      Long dealId, Integer revisionId)
      throws DealNotFoundException {

    List<DocumentDto> DocumentDtos = new ArrayList<>();

    // Process artifacts for documents related to dealId if provided
    if (dealId != null) {
      processInstanceRepository.findProcessInstancesByDealIdOrCoInvDealsId(dealId).forEach(
          processInstance -> processInstance.getProcessInstanceReachedSteps().forEach(
              step -> step.getProcessInstanceReachedArtifacts().forEach(
                  artifact -> {
                    if (!artifact.getValidatedVersions().isEmpty()
                        && artifact.getState() == ProcessInstanceArtifactStateEnum.VALIDATED) {
                      ProcessArtifactInstanceVersion lastVersion = artifact.getValidatedVersions()
                          .get(artifact.getValidatedVersions().size() - 1);
                      lastVersion.getDocumentList().forEach(
                          doc -> DocumentDtos.add(documentMapper.documentToDocumentDto(doc))
                      );
                    }
                  }
              )
          )
      );
    }

    // Fetch company based on entityId and revisionId
    Company company = companyService.findCompanyByEntityIdAndRevisionId(false, entityId, revisionId);

    // Retrieve documents based on ESG status
    List<Document> documents = isEsgDocument ? findByEsgCompany(company, revisionId)
        : findByCompany(company, revisionId);

    // Get fund document access configuration if dealId is provided
    FundDocumentAccessConfig fundDocumentAccessConfig = null;
    if (dealId != null) {
      List<FundDocumentAccessConfig> fundDocumentAccessConfigList = fundDocumentAccessConfigRepository.findByDealId(dealId);
      fundDocumentAccessConfig = !fundDocumentAccessConfigList.isEmpty() ? fundDocumentAccessConfigList.get(0) : null;
    }

    // Convert documents to DTOs using the configuration if available
    if (fundDocumentAccessConfig != null) {
      DocumentDtos.addAll(documentsUtilsService.getDocumentDtoList(documents, fundDocumentAccessConfig));
    } else {
      DocumentDtos.addAll(documents.stream()
          .map(document -> documentMapper.documentToDocumentDto(document, isEsgDocument))
          .collect(Collectors.toList()));
    }

    // Wrap and return the result
    Long count = (long) DocumentDtos.size();
    return new ResultListWrapper<>(count, DocumentDtos);
  }

  @Override
  @Transactional
  public ResultListWrapper<DocumentDto> getCompanyDealDocumentsPageByEntity(DocumentsFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long entityId,
      boolean isEsgDocument, Long dealId, Integer revisionId)
      throws DealNotFoundException {

    specificationConfig.setSearchFields(
        Arrays.asList("name", "relatedTo.name", "year", "description", "category.name"));

    if (entityId != null && dealId == null) {
      filter.getEntityIds().add(entityId);
    }
    if (dealId != null) {
      filter.getEntityIds().clear();
      filter.getEntityIds().add(dealId);
    }

    if (isEsgDocument) {
      filter.getLinkedToEnums().add(DocumentLinkedToEnum.ESG);
    }

    List<Long> lastVersionsIds = new ArrayList<>();
    if (dealId != null) {
      processInstanceRepository.findProcessInstancesByDealIdOrCoInvDealsId(dealId).forEach(
          processInstance -> processInstance.getProcessInstanceReachedSteps().forEach(
              step -> step.getProcessInstanceReachedArtifacts().forEach(
                  artifact -> {
                    if (!artifact.getValidatedVersions().isEmpty()
                        && artifact.getState() == ProcessInstanceArtifactStateEnum.VALIDATED) {
                      ProcessArtifactInstanceVersion lastVersion = artifact.getValidatedVersions()
                          .get(artifact.getValidatedVersions().size() - 1);
                      lastVersionsIds.add(lastVersion.getId());
                    }
                  }
              )
          )
      );
      filter.getLastVersionsIds().addAll(lastVersionsIds);
    }

    Specification<Document> specification = Specification.where(
        new EntitySpecification<>(edmSpecificationProviderImpl.getDocumentSpecification(filter), specificationConfig));

    List<Document> documents = documentRepository.findAll(specification);

    FundDocumentAccessConfig fundDocumentAccessConfig = null;
    if (dealId != null) {
      List<FundDocumentAccessConfig> fundDocumentAccessConfigList = fundDocumentAccessConfigRepository.findByDealId(dealId);
      fundDocumentAccessConfig = !fundDocumentAccessConfigList.isEmpty() ? fundDocumentAccessConfigList.get(0) : null;
    }

    List<DocumentDto> DocumentDtos;
    if (fundDocumentAccessConfig != null) {
      DocumentDtos = documentsUtilsService.getDocumentDtoList(documents, fundDocumentAccessConfig);
    } else {
      DocumentDtos = documents.stream()
          .map(document -> documentMapper.documentToDocumentDto(document, isEsgDocument))
          .collect(Collectors.toList());
    }

    Long count = (long) DocumentDtos.size();
    return new ResultListWrapper<>(count, DocumentDtos);
  }

  private List<Document> findDocumentsFromRepository(Long entityId, Integer revisionId) {
    if (revisionId == null) {
      return documentRepository.findDocumentsByAfricinvestEntity_Id(entityId);
    } else {
      return fundRepository.findFundDocumentsAtSpecificRevision(entityId, revisionId);
    }
  }

  private List<FundDocumentAccessConfig> findDocumentAccessConfigFromRepository(Long entityId,
      Integer revisionId) {
    if (revisionId == null) {
      return fundDocumentAccessConfigRepository.findByFundId(
          entityId);
    } else {
      return fundRepository.findFundDocumentAccessConfigAtSpecificRevision(
          entityId, revisionId);
    }
  }

  private List<Document> findByEsgCompany(Company company, Integer revisionId) {
    if (revisionId == null) {
      return documentRepository.findByEsgCompany(company);
    } else {
      return company.getEsgDocuments();
    }
  }

  private List<Document> findByCompany(Company company, Integer revisionId) {
    if (revisionId == null) {
      return documentRepository.findByCompany(company);
    } else {
      return company.getDocuments();
    }
  }

}
