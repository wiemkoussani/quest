package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.grantmanagement.ProjectDto;
import com.africinvest.erp.dto.grantmanagement.ProjectFilterDto;
import com.africinvest.erp.service.grantmanagement.IProjectService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/projects")
public class ProjectController {

  private final IProjectService projectService;

  @GetMapping
  public List<ProjectDto> getProjects() {
    return projectService.getProjects();
  }

  @GetMapping(value = "/promoter/{id}")
  public List<ProjectDto> getProjectByPromoter(@PathVariable Long id) {
    return projectService.getProjectsByPromoter(id);
  }

  @PostMapping("/page")
  public ResponseEntity<ResultListWrapper<ProjectDto>> getProjectsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody ProjectFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        projectService.getProjectsPage(filter, pageRequest, specificationConfig), HttpStatus.OK);
  }

  @PostMapping("/page/promoter/{id}")
  public ResponseEntity<ResultListWrapper<ProjectDto>> getProjectsPageByPromoter(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody ProjectFilterDto filter,
      @PathVariable Long id) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        projectService.getProjectsPageByPromoter(filter, pageRequest, specificationConfig, id), HttpStatus.OK);
  }
}
