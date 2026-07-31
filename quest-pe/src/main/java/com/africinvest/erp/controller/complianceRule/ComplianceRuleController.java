package com.africinvest.erp.controller.complianceRule;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityDto;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityFieldDto;
import com.africinvest.erp.dto.complianceRule.ComplianceRuleDto;
import com.africinvest.erp.dto.complianceRule.EntitySearchDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/compliance-rules")
public class ComplianceRuleController {

  private final IComplianceRuleService complianceRuleService;


  @PostMapping()
  public ResponseEntity<ComplianceRuleDto> postRule(@RequestBody ComplianceRuleDto ruleDto) {
    ResponseEntity<ComplianceRuleDto> rule = null;
    if (ruleDto != null) {
      rule = new ResponseEntity<>(complianceRuleService.saveRule(ruleDto), HttpStatus.CREATED);
    }
    return rule;
  }

  @DeleteMapping(value = "/{ruleId}")
  public ResponseEntity<Boolean> deleteRule(@PathVariable Long ruleId) {
    boolean deleted = complianceRuleService.deleteRule(ruleId);
    return new ResponseEntity<>(deleted, deleted ? HttpStatus.OK : HttpStatus.CONFLICT);
  }


  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<ComplianceRuleDto>> getRulesPage(

      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm
  ) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(
        "id",
        "DESC",
        "",
        searchTerm
    );
    ResultListWrapper<ComplianceRuleDto> result = complianceRuleService.getRulesPage(
        pageRequest,
        specificationConfig
    );
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @GetMapping(value = "/non-deletable-rules")
  public ResponseEntity<Set<Long>> getRulesPage() {
    Set<Long> result = complianceRuleService.getNonDeletableRules();
    return new ResponseEntity<>(result, HttpStatus.OK);
  }


  @GetMapping(value = "/page/filter")
  public ResponseEntity<ResultListWrapper<ComplianceRuleDto>> getRulesPage(

      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "scope", required = false, defaultValue = "") String scope,
      @RequestParam(name = "partialName", required = false, defaultValue = "") String partialName) {
    ResultListWrapper<ComplianceRuleDto> result = complianceRuleService.getRulesPage(page,
        itemPerPage, scope, partialName);
    return new ResponseEntity<>(result, HttpStatus.OK);
  }


  @GetMapping(value = "/page/name_and-scope")
  public ResponseEntity<ResultListWrapper<ComplianceRuleDto>> getRulesPageByNameAndScopeId(

      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "scopeId", required = true) Long scopeId,
      @RequestParam(name = "partialName", required = false, defaultValue = "") String partialName) {
    ResultListWrapper<ComplianceRuleDto> result = complianceRuleService.getRulesPageByNameAndScopeId(
        page,
        itemPerPage, scopeId, partialName);
    return new ResponseEntity<>(result, HttpStatus.OK);
  }


  @GetMapping(value = "/entities")
  public ResponseEntity<List<ComplianceEntityDto>> getComplianceEntities() {
    List<ComplianceEntityDto> entityScopeEnumList = complianceRuleService.getComplianceEntityDtos();
    return new ResponseEntity<>(entityScopeEnumList, HttpStatus.OK);
  }

  @GetMapping(value = "/rule-scope-fields/{scopeId}")
  public ResponseEntity<List<ComplianceEntityFieldDto>> getRuleScopeFieldsList(
      @PathVariable Long scopeId) {
    List<ComplianceEntityFieldDto> result = complianceRuleService.getComplianceEntityFieldDtos(
        scopeId);
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @GetMapping(value = "/entities/search")
  public ResponseEntity<List<AfricinvestEntityDto>> getEntities(
      @RequestParam("classPath") String classPath,
      @RequestParam("searchTerm") String searchTerm) {
    List<AfricinvestEntityDto> result = complianceRuleService.getEntities(classPath,
        searchTerm);
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @PostMapping(value = "/non-africinvest-entities")
  public ResponseEntity<List<AfricinvestEntityDto>> getNonAfricinvestEntities(
      @RequestBody EntitySearchDto entitySearchDto) {
    List<AfricinvestEntityDto> result = complianceRuleService.getNonAfricinvestEntities(
        entitySearchDto.getClassPaths(), entitySearchDto.getPartialName(),
        entitySearchDto.getNamedWithString(), entitySearchDto.getEntityName(), entitySearchDto.getFilters());
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @PostMapping(value = "/africinvest-entities")
  public ResponseEntity<List<AfricinvestEntityDto>> getAfricinvestEntities(
      @RequestBody EntitySearchDto entitySearchDto) {
    List<AfricinvestEntityDto> result = complianceRuleService.getAfricinvestEntities(
        entitySearchDto.getClassPaths(), entitySearchDto.getPartialName(), entitySearchDto.getFilters());
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @GetMapping(value = "/type-is-name")
  public ResponseEntity<ComplianceEntityDto> getComplianceEntityUsingTypeIsName(
      @RequestParam(name = "entityFieldId") Long entityFieldId,
      @RequestParam(name = "typeIsName") String typeIsName) {
    return new ResponseEntity<>(
        complianceRuleService.getComplianceEntityUsingTypeIsName(entityFieldId, typeIsName),
        HttpStatus.OK);
  }

  @GetMapping(value = "/class-path")
  public ResponseEntity<ComplianceEntityDto> getComplianceEntityUsingClassPath(
      @RequestParam(name = "entityClassPath") String entityClassPath) {
    return new ResponseEntity<>(
        complianceRuleService.getComplianceEntityUsingClassPath(entityClassPath),
        HttpStatus.OK);
  }

  @GetMapping(value = "/enum")
  public ResponseEntity<ComplianceEntityDto> getComplianceEntityUsingEnum(
      @RequestParam(name = "enum") AfricinvestEntityEnumType enumValue) {
    return new ResponseEntity<>(
        complianceRuleService.getComplianceEntityUsingEnum(enumValue),
        HttpStatus.OK);
  }


  @GetMapping(value = "/parameters")
  public ResponseEntity<List<AfricinvestEntityDto>> getParameters(
      @RequestParam(name = "partialName") String partialName,
      @RequestParam(name = "parameterTypes") List<ParameterTypeEnum> parameterTypes) {
    return new ResponseEntity<>(
        complianceRuleService.getParameters(partialName, parameterTypes),
        HttpStatus.OK);
  }

  @GetMapping(value = "/alert-role-field/{scopeId}")
  public ResponseEntity<List<ComplianceEntityFieldDto>> getAlertRoleFieldWithScopeId(
      @PathVariable Long scopeId) {
    return new ResponseEntity<>(
        complianceRuleService.getAlertRoleFieldWithScopeId(scopeId),
        HttpStatus.OK);
  }

  @GetMapping(value = "/scope-name-and-label")
  public ResponseEntity<List<ComplianceRuleDto>> getRulesByScopeAndLabel(
      @RequestParam(name = "scope", defaultValue = "") String scope,
      @RequestParam(name = "partialName", defaultValue = "") String partialName) {
    List<ComplianceRuleDto> result = complianceRuleService.getRulesByScopeAndLabel(scope, partialName);
    return new ResponseEntity<>(result, HttpStatus.OK);
  }


  @GetMapping(value = "/non-africinvest-entities")
  public ResponseEntity<List<AfricinvestEntityDto>> getNonAfricinvestEntitiesByIds(
      @RequestParam(name = "classPath", required = false) String classPath,
      @RequestParam(name = "valueIds", required = false) List<Long> valueIds) {
    List<AfricinvestEntityDto> result = complianceRuleService.getEntitiesById(classPath, valueIds).stream().toList();
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @GetMapping(value = "/africinvest-entities")
  public ResponseEntity<List<AfricinvestEntityDto>> getAfricinvestEntitiesByIds(
      @RequestParam(name = "valueIds", required = false) List<Long> valueIds) {
    List<AfricinvestEntityDto> result = complianceRuleService.getAfricinvestEntitiesByIds(valueIds);
    return new ResponseEntity<>(result, HttpStatus.OK);
  }


}
