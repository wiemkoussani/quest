package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.TemplateGroupDto;
import com.africinvest.erp.dto.deliverables.TemplateGroupPair;
import com.africinvest.erp.service.Deliverables.ITemplateGroupsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/templates/groups")
public class TemplateGroupsController {
  
  private final ITemplateGroupsService templateGroupsService;


  @PostMapping()
  public ResponseEntity<?> saveTemplateGroups(@RequestBody TemplateGroupDto req) {
    try {
      TemplateGroupDto response = this.templateGroupsService.saveTemplateGroup(req);
      return new ResponseEntity<>(response, HttpStatus.CREATED);
    } catch (IllegalArgumentException ex) {
      return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }
  }

  @PutMapping(value = "/{id}")
  public ResponseEntity<TemplateGroupDto> updateTemplateGroups(@RequestBody TemplateGroupDto req) {
    return new ResponseEntity<>(this.templateGroupsService.saveTemplateGroup(req),
        HttpStatus.OK);
  }

  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<TemplateGroupDto>> getTemplateGroupsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "categoryLabel") String categoryLabel) {
    return new ResponseEntity<>(
        this.templateGroupsService.getTemplateGroup(page, itemPerPage, categoryLabel), HttpStatus.OK);
  }

  @DeleteMapping(value = "/{id}")
  public ResponseEntity<TemplateGroupDto> deleteTemplateGroup(@PathVariable Long id) {
    return new ResponseEntity<>(this.templateGroupsService.deleteTemplateGroup(id),
        HttpStatus.OK);
  }

  @PostMapping(value = "/sheet")
  public ResponseEntity<Void> addGroupToTemplateByTemplateName(
      @RequestBody TemplateGroupPair request) {
    this.templateGroupsService.addGroupToTemplateByTemplateName(request);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
