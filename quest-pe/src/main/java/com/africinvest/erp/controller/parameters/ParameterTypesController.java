package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters")
public class ParameterTypesController {


  private final IParameterTypesService parameterTypesService;

  @PostMapping(value = "/type")
  public ResponseEntity<List<ParameterDto>> getParametersByType(
      @RequestBody ParameterTypeEnum type) {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(type),
        HttpStatus.OK
    );
  }
  @PostMapping(value = "/contact/filter/type")
  public ResponseEntity<List<ParameterDto>> getContactFilterParametersByType(
          @RequestBody List<String> types) {
    return new ResponseEntity<>(
            parameterTypesService.getParameterByType(types),
            HttpStatus.OK
    );
  }

  @GetMapping("/contact-types")
  public List<ParameterDto> getContactTypes() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_TYPE);
  }

  @GetMapping(value = "/meeting-types")
  public ResponseEntity<List<ParameterDto>> getFundMeetingTypes() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.FUND_MEETING_TYPE),
        HttpStatus.OK);
  }

  @GetMapping(value = "/positions-types")
  public ResponseEntity<List<ParameterDto>> getUserPositions() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.USER_POSITION), HttpStatus.OK);
  }


  @GetMapping(value = "/main-terms-types")
  public ResponseEntity<List<ParameterDto>> getMainTerms() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.MAIN_TERMS), HttpStatus.OK);
  }

  @GetMapping(value = "/key-figures-types")
  public ResponseEntity<List<ParameterDto>> getKeyFigures() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.KEY_FIGURES), HttpStatus.OK);
  }

  @GetMapping(value = "/cash-in-cash-out-types")
  public ResponseEntity<List<ParameterDto>> getCashInOut() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.CASH_IN_OUT), HttpStatus.OK);
  }

  @GetMapping(value = "/committee-members-types")
  public ResponseEntity<List<ParameterDto>> getCommitteeMembers() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.COMMITTEE_MEMBER),
        HttpStatus.OK);
  }

  @GetMapping(value = "/deal-stakeholder-roles-types")
  public ResponseEntity<List<ParameterDto>> getDealStakeholderRoles() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_STAKEHOLDER_ROLE),
        HttpStatus.OK);
  }


  @GetMapping(value = "/investment-range-types")
  public ResponseEntity<List<ParameterDto>> getInvestmentRanges() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTMENT_RANGE),
        HttpStatus.OK);

  }

  @GetMapping(value = "/cashflow-stages")
  public ResponseEntity<List<ParameterDto>> getCashFlowStages() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.CASHFLOW_STAGE), HttpStatus.OK);

  }

  @GetMapping(value = "/committee-member-types")
  public ResponseEntity<List<ParameterDto>> getCommitteeMemberTypes() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.COMMITTEE_MEMBER_TYPE),
        HttpStatus.OK);
  }

  @GetMapping(value = "/executive-committee-title-types")
  public ResponseEntity<List<ParameterDto>> getExecutiveCommitteeTitle() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.EXECUTIVE_COMMITTEE_TITLE),
        HttpStatus.OK);
  }

  @GetMapping(value = "/valuation-at-entry-types")
  public ResponseEntity<List<ParameterDto>> getvaluationAtEntry() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.VALUATION_AT_ENTRY),
        HttpStatus.OK);
  }

  @GetMapping(value = "/investment-type-types")
  public ResponseEntity<List<ParameterDto>> getInvestmentTypeParameters() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTMENT_TYPE),
        HttpStatus.OK);
  }

  @GetMapping(value = "/kyc-types")
  public ResponseEntity<List<ParameterDto>> getKycParameters() {
    return new ResponseEntity<>(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.KYC_RISK), HttpStatus.OK);
  }

}
