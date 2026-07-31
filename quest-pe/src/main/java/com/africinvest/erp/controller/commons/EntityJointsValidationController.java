package com.africinvest.erp.controller.commons;

import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.commons.EntityJointsValidation;
import com.africinvest.erp.service.Company.ICompanyCheckService;
import com.africinvest.erp.service.Fund.IFundShareholdingCheckService;
import com.africinvest.utils.EntityJointsValidationResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp")
public class EntityJointsValidationController {

  private final EntityJointsValidation entityJointsValidation;
  private final ICompanyCheckService companyCheckService;
  private final IFundShareholdingCheckService fundShareholdingCheckService;

  @GetMapping(value = "/contacts/check-entity-joints/{contactId}")
  public ResponseEntity<EntityJointsValidationResult> verifyContactDeleteValidity(
      @PathVariable Long contactId) {
    return new ResponseEntity<>(entityJointsValidation.checkEntityJoints(Contact.class, contactId), HttpStatus.OK);

  }

  @GetMapping(value = "/users/check-entity-joints/{userId}")
  public ResponseEntity<EntityJointsValidationResult> verifyUserDeleteValidity(
      @PathVariable Long userId) {
    return new ResponseEntity<>(entityJointsValidation.checkEntityJoints(AIUser.class, userId), HttpStatus.OK);

  }


  @GetMapping(value = "/funds/check-entity-joints/{fundId}")
  public ResponseEntity<EntityJointsValidationResult> verifyFundExistence(
      @PathVariable Long fundId) {
    return new ResponseEntity<>(entityJointsValidation.checkEntityJoints(Fund.class, fundId), HttpStatus.OK);
  }

  @GetMapping(value = "/edm/check-entity-joints/{documentId}")
  public ResponseEntity<EntityJointsValidationResult> verifyDocumentDeleteValidity(
      @PathVariable Long documentId) {
    return new ResponseEntity<>(entityJointsValidation.checkEntityJoints(Document.class, documentId), HttpStatus.OK);

  }

  @GetMapping(value = "/loans/check-entity-joints/{loanId}")
  public ResponseEntity<EntityJointsValidationResult> verifyLoanDeleteValidity(
      @PathVariable Long loanId) {
    return new ResponseEntity<>(entityJointsValidation.checkEntityJoints(Loan.class, loanId), HttpStatus.OK);
  }

  @GetMapping(value = "/investors/check-entity-joints/{investorId}")
  public ResponseEntity<EntityJointsValidationResult> verifyInvestorExistence(
      @PathVariable Long investorId) {
    return new ResponseEntity<>(entityJointsValidation.checkEntityJoints(Investor.class, investorId), HttpStatus.OK);
  }

  @GetMapping(value = "/investor-vehicles/check-entity-joints/{investorVehicleId}")
  public ResponseEntity<EntityJointsValidationResult> verifyInvestorVehiclesExistence(
      @PathVariable Long investorVehicleId) {
    return new ResponseEntity<>(entityJointsValidation.checkEntityJoints(InvestorVehicle.class, investorVehicleId), HttpStatus.OK);
  }

  @GetMapping(value = "/spv/check-entity-joints/{spvId}")
  public ResponseEntity<EntityJointsValidationResult> verifySpvDealExistence(
      @PathVariable Long spvId) {
    return new ResponseEntity<>(entityJointsValidation.checkEntityJoints(SPV.class, spvId), HttpStatus.OK);
  }

  @GetMapping(value = "/deals/check-entity-joints/{dealId}")
  public ResponseEntity<EntityJointsValidationResult> verifyDeleteValidity(
      @PathVariable Long dealId) {
    return new ResponseEntity<>(
        entityJointsValidation.checkEntityJoints(Deal.class, dealId), HttpStatus.OK);
  }

  @GetMapping(value = "/portfolios/receivable/check-entity-joints/{userId}")
  public ResponseEntity<EntityJointsValidationResult> verifyReceivableDeleteValidity(
      @PathVariable Long userId) {
    return new ResponseEntity<>(
        entityJointsValidation.checkEntityJoints(Receivable.class, userId), HttpStatus.OK);
  }

  @GetMapping(value = "/companies/check-entity-joints/{companyId}")
  public ResponseEntity<EntityJointsValidationResult> verifyExistence(
      @PathVariable Long companyId) {
    return new ResponseEntity<>(
        companyCheckService.checkDeleteCompanyByCategory(companyId), HttpStatus.OK);
  }

  @GetMapping(value = "/fund-shareholding/check-entity-joints/{fundShareholdingId}")
  public ResponseEntity<EntityJointsValidationResult> verifyNoticeDeleteValidity(
      @PathVariable Long fundShareholdingId) {
    return new ResponseEntity<>(
        fundShareholdingCheckService.checkFundShareholdingEntityJoints(fundShareholdingId), HttpStatus.OK);
  }

  @GetMapping(value = "/compliance-rules/check-entity-joints/{complianceRuleId}")
  public ResponseEntity<EntityJointsValidationResult> verifyComplianceRulealidity(
      @PathVariable Long complianceRuleId) {
    return new ResponseEntity<>(
        entityJointsValidation.checkEntityJoints(ComplianceRule.class, complianceRuleId), HttpStatus.OK);
  }

}
