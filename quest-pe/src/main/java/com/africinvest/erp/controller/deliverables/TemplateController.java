package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import com.africinvest.erp.dto.deliverables.TemplateRepresentationDto;
import com.africinvest.erp.exception.TemplateInstanceNotFoundException;
import com.africinvest.erp.service.Deliverables.ITemplateMetricsService;
import com.africinvest.erp.service.Deliverables.ITemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/templates")
public class TemplateController {

  private final ITemplateService templateService;

  private final ITemplateMetricsService templateMetricsService;


  @ExceptionHandler(value = {TemplateInstanceNotFoundException.class})
  public ResponseEntity<Void> handleException(TemplateInstanceNotFoundException exception) {
    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
  }

  @PostMapping
  public ResponseEntity<TemplateDto> saveTemplate(@RequestBody TemplateDto templateReq) {
    ResponseEntity<TemplateDto> response = null;
    if (templateReq != null) {
      response = new ResponseEntity<>(templateService.saveTemplate(templateReq),
          HttpStatus.CREATED);
    }
    return response;
  }


  @PutMapping(value = "/{templateId}")
  public ResponseEntity<TemplateDto> updateTemplate(@PathVariable Long templateId,
                                                    @RequestBody TemplateDto templateReq) {
    return new ResponseEntity<>(
        this.templateService.updateTemplate(templateId, templateReq),
        HttpStatus.OK);
  }

  @PostMapping(value = "/clone")
  public ResponseEntity<TemplateDto> cloneTemplate(@RequestBody TemplateDto templateDto) {
    return new ResponseEntity<>(this.templateService.cloneTemplate(templateDto),
        HttpStatus.OK);
  }

  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<TemplateDto>> getTemplatePage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    return new ResponseEntity<>(
        templateService.getTemplatePage(
            page, itemPerPage, sortField, order, groupByField, searchTerm),
        HttpStatus.OK);
  }

  @GetMapping()
  public ResponseEntity<List<TemplateDto>> getAllTemplates() {
    return new ResponseEntity<>(templateService.getAllTemplates(), HttpStatus.OK);
  }

  @GetMapping(value = "/{category}")
  public ResponseEntity<List<TemplateDto>> getTemplatesByCategory(@PathVariable String category) {
    return new ResponseEntity<>(templateService.getTemplatesByMetricCategory(category),
        HttpStatus.OK);
  }

  @PostMapping(value = "/{templateId}/representation")
  public ResponseEntity<Void> saveTemplateRepresentation(@PathVariable Long templateId,
                                                         @RequestBody TemplateRepresentationDto dto) {
    return new ResponseEntity<>(templateService.saveTemplateRepresentation(templateId, dto),
        HttpStatus.OK);
  }


  @DeleteMapping(value = "/{templateId}")
  public void deleteTemplate(@PathVariable Long templateId) {
    templateMetricsService.removeTemplate(templateId);
  }


  @PostMapping(value = "/validate/template-name")
  Map<String, Boolean> checkDuplicateName(@RequestBody String templateName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("alreadyExists", templateService.validName(templateName));
    return map;
  }


}
