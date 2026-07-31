package com.africinvest.erp.controller.process;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.workflow.ProcessDefinitionDto;
import com.africinvest.erp.service.process.IProcessBuilderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/definitions")
public class ProcessBuilderController {

  private final IProcessBuilderService processBuilderService;


  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<ProcessDefinitionDto>> getProcessDefinitionPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        processBuilderService.getProcessDefinitionPage(pageRequest, specificationConfig),
        HttpStatus.OK);
  }

  @GetMapping()
  public ResponseEntity<List<ProcessDefinitionDto>> getProcessDefinitionList() {
    return new ResponseEntity<>(
        processBuilderService.getProcessDefinitionList(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/deals/{id}")
  public ResponseEntity<List<ProcessDefinitionDto>> getProcessDefinitionListByDeal(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processBuilderService.getProcessDefinitionListByDealId(id), HttpStatus.OK);
  }

  @GetMapping(value = "/custom-workflows/{id}")
  public ResponseEntity<List<ProcessDefinitionDto>> getProcessDefinitionListByWorkflow(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processBuilderService.getProcessDefinitionListByWorkflowId(id), HttpStatus.OK);
  }

  @GetMapping(value = "/{id}")
  public ResponseEntity<ProcessDefinitionDto> getprocessDefinitionById(@PathVariable Long id) {
    ProcessDefinitionDto processDefinitionDto = processBuilderService.getProcessDefinitionById(id);
    return new ResponseEntity<>(processDefinitionDto, HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<?> saveProcess(@RequestBody ProcessDefinitionDto process) {
    return new ResponseEntity<>(
        processBuilderService.saveProcessDefinition(process),
        HttpStatus.CREATED);
  }

  @PutMapping()
  public ResponseEntity<?> updateProcess(@RequestBody ProcessDefinitionDto process) {
    return new ResponseEntity<>(
        processBuilderService.updateProcessDefinition(process),
        HttpStatus.OK);
  }

  @DeleteMapping(value = "/{id}")
  public ResponseEntity<?> removeProcess(@PathVariable Long id) {
    processBuilderService.removeProcessDefinition(id);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
