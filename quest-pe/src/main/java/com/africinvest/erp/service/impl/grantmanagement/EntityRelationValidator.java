package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.Project;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.ProjectRepository;
import com.africinvest.erp.service.grantmanagement.IEntityRelationValidator;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.impl.grantmanagement.imports.GrantImportUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@AllArgsConstructor
public class EntityRelationValidator implements IEntityRelationValidator {

  private final GrantImportUtils grantImportUtils;
  private final ContactRepository contactRepository;
  private final ProjectRepository projectRepository;
  private final GrantRepository grantRepository;
  private final IImportExceptionHistoryService importExceptionsHistoryService;

  @Override
  public boolean testAllEntitiesRelationValidation(String filePath, GrantStatusEnum status) {
    return testCompanyPromoterRelationValidation(filePath, status)
        && testGrantProjectRelationValidation(filePath, status)
        && testProjectCompanyRelationValidation(filePath, status);
  }

  public boolean testCompanyPromoterRelationValidation(String filePath, GrantStatusEnum status) {
    String uniqueIdentifier = grantImportUtils.getCompanyUniqueIdentifierFromSheet(filePath);
    Optional<Contact> contact = contactRepository.findByCompanyRelatedToProject(uniqueIdentifier);
    if (contact.isPresent() && contact.get().getCinPassport() != null) {
      String cinPassportFromSheet = GrantImportUtils.getPromoterCinPassportFromSheet(filePath);

      if (!cinPassportFromSheet.equals(contact.get().getCinPassport())) {
        importExceptionsHistoryService.save(
            importExceptionsHistoryService.createInvalidEntityRelationException(status, ImportTypeEnum.COMPANY, contact.get().getFullName(),
                filePath));
        throw new IllegalStateException("The company is already linked to promoter " + contact.get().getFullName());
      }
    }
    return true;
  }

  public boolean testProjectCompanyRelationValidation(String filePath, GrantStatusEnum status) {
    String declarationDepositCertificateNumber = grantImportUtils.getProjectDeclarationDepositCertificateNumberFromSheet(filePath);
    Optional<Project> project = projectRepository.findByDeclarationDepositCertificateNumber(declarationDepositCertificateNumber);
    if (project.isPresent()) {
      String companyUniqueIdentifier = grantImportUtils.getCompanyUniqueIdentifierFromSheet(filePath);

      if (!companyUniqueIdentifier.equals(project.get().getCompany().getUniqueIdentifier())) {
        importExceptionsHistoryService.save(
            importExceptionsHistoryService.createInvalidEntityRelationException(status, ImportTypeEnum.PROJECT,
                project.get().getCompany().getName(), filePath));
        throw new IllegalStateException("The project is already linked to company " + project.get().getCompany().getName());
      }
    }
    return true;
  }

  public boolean testGrantProjectRelationValidation(String filePath, GrantStatusEnum status) {
    Optional<FtiGrant> grant = Optional.empty();

    String benefitDecisionNumberFromSheet = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    List<FtiGrant> grants = grantRepository.findByBenefitGrantDecisionNumber(benefitDecisionNumberFromSheet);

    if (!grants.isEmpty()) {
      if (grants.size() > 1) {
        grant = grants.stream()
            .filter(selectedGrant -> selectedGrant.getBenefitName().equals(GrantTypeEnum.REGIONAL_DEVELOPMENT_GRANT))
            .findFirst();
      } else {
        grant = grants.stream().findFirst();
      }
    }

    grant.ifPresent(selectedGrant -> {
      String declarationDepositCertificateNumber = grantImportUtils.getProjectDeclarationDepositCertificateNumberFromSheet(filePath);

      if (!declarationDepositCertificateNumber.equals(selectedGrant.getProject().getDeclarationDepositCertificateNumber())) {
        importExceptionsHistoryService.save(
            importExceptionsHistoryService.createInvalidEntityRelationException(status, ImportTypeEnum.GRANT,
                selectedGrant.getProject().getDeclarationDepositCertificateNumber(), filePath));
        throw new IllegalStateException(
            "The grant is already linked to project " + selectedGrant.getProject().getDeclarationDepositCertificateNumber());
      }
    });
    return true;
  }
}
