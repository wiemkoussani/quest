package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.grantmanagement.FtiGrantDto;
import com.africinvest.erp.dto.grantmanagement.FtiGrantFilterDto;
import com.africinvest.erp.dto.grantmanagement.GrantDatesDto;
import com.africinvest.erp.dto.grantmanagement.UnlockRequestHistoryDto;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.service.edm.IEdmService;
import com.africinvest.erp.service.grantmanagement.IFtiGrantService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/grants")
public class GrantController {

  private final IFtiGrantService ftiGrantService;
  private final IEdmService edmService;

  @GetMapping
  public List<FtiGrantDto> getFtiGrants() {
    return ftiGrantService.getFtiGrants();
  }

  @GetMapping("/{id}")
  public FtiGrantDto getFtiGrant(@PathVariable Long id) {
    return ftiGrantService.getGrantById(id);
  }

  @PostMapping("/page")
  public ResponseEntity<ResultListWrapper<FtiGrantDto>> getFtiGrantsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FtiGrantFilterDto filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        ftiGrantService.getFtiGrantsPage(filter, pageRequest, specificationConfig), HttpStatus.OK);
  }

  @PostMapping("/page/promoter/{id}")
  public ResponseEntity<ResultListWrapper<FtiGrantDto>> getFtiGrantsPageByPromoter(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FtiGrantFilterDto filter,
      @PathVariable Long id) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        ftiGrantService.getFtiGrantsPageByPromoter(filter, pageRequest, specificationConfig, id), HttpStatus.OK);
  }

  @PostMapping("/page/project/{id}")
  public ResponseEntity<ResultListWrapper<FtiGrantDto>> getFtiGrantsPageByProject(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FtiGrantFilterDto filter,
      @PathVariable Long id) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        ftiGrantService.getFtiGrantsPageByProject(filter, pageRequest, specificationConfig, id), HttpStatus.OK);
  }

  @GetMapping(value = "/unlock-requests/{id}")
  public List<UnlockRequestHistoryDto> getFtiGrantsUnlockRequests(@PathVariable Long id) {
    return ftiGrantService.getFtiGrantsUnlockRequests(id);
  }

  @GetMapping(value = "/grant-dates/{id}")
  public GrantDatesDto getGrantDatesByGrantId(@PathVariable Long id) {
    return ftiGrantService.getFtiGrantsDates(id);
  }

  @GetMapping(value = "/project/{id}")
  public List<FtiGrantDto> getFtiGrantsByProject(@PathVariable Long id) {
    return ftiGrantService.getFtiGrantsByProject(id);
  }

  @GetMapping(value = "/promoter/{id}")
  public List<FtiGrantDto> getFtiGrantsByPromoter(@PathVariable Long id) {
    return ftiGrantService.getFtiGrantsByPromoter(id);
  }

  @PostMapping(value = "/documents/{id}")
  public ResponseEntity<ResultListWrapper<DocumentDto>> findDocumentsByRequest(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @PathVariable Long id) {
    return new ResponseEntity<>(edmService.findDocumentsPageByGrant(id),
        HttpStatus.OK);
  }

  @GetMapping("/status")
  public List<FtiGrantDto> getGrantsByStatus(@RequestParam(name = "status") GrantStatusEnum status) {
    return ftiGrantService.getByStatus(status);
  }

  @GetMapping(value = "/unlockRequestHistory/{id}")
  public FtiGrantDto getFtiGrantByUnlockRequestId(@PathVariable Long id) {
    return ftiGrantService.getByUnlockRequestHistory(id);
  }
}

