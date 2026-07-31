package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.deliverables.TemplateAffectationParameters;
import com.africinvest.erp.dto.deliverables.TemplateAllocationDto;
import com.africinvest.erp.dto.deliverables.TemplateDefaultAllocationDto;
import com.africinvest.erp.dto.deliverables.TemplateRuleDto;
import com.africinvest.erp.service.Deliverables.ITemplateAffectationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/templates/affectations")
public class TemplateAffectationController {

  private final ITemplateAffectationService templateAffectationService;


  @GetMapping(value = "/parameters")
  public ResponseEntity<TemplateAffectationParameters> getTemplateAffectationParameters() {
    return new ResponseEntity<>(
        this.templateAffectationService.getTemplateAffectationParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/rules")
  public ResponseEntity<List<TemplateRuleDto>> getTemplateRules(
      @RequestParam(name = "category", required = true) String category) {
    return new ResponseEntity<>(
        this.templateAffectationService.getTemplateRules(category),
        HttpStatus.OK);
  }

  @GetMapping(value = "/default")
  public ResponseEntity<TemplateDefaultAllocationDto> getTemplateDefaultAllocation(
      @RequestParam(name = "category", required = true) String category) {
    return new ResponseEntity<>(
        this.templateAffectationService.getTemplateDefaultAllocationByCategory(category),
        HttpStatus.OK);
  }

  @PostMapping(value = "/rules")
  public ResponseEntity<Void> saveTemplateRules(
      @RequestParam(name = "category", required = true) String category,
      @RequestBody TemplateAllocationDto templateAllocationDto) {
    this.templateAffectationService.saveTemplateRules(category, templateAllocationDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @DeleteMapping(value = "/rules/{ruleId}")
  public ResponseEntity<Void> deleteTemplateRules(@PathVariable Long ruleId) {
    this.templateAffectationService.deleteTemplateRule(ruleId);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
