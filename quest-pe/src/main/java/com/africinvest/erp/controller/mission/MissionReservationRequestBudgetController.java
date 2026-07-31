package com.africinvest.erp.controller.mission;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.mission.BudgetDto;
import com.africinvest.erp.dto.mission.MissionBudgetFilterDto;
import com.africinvest.erp.service.Mission.IBudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/mission-request-budgets")
@RequiredArgsConstructor
public class MissionReservationRequestBudgetController {

  private final IBudgetService budgetService;

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<BudgetDto>> getBudgetsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody MissionBudgetFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        budgetService.getBudgetsPage(filter, pageRequest, specificationConfig), HttpStatus.OK);
  }

  @PostMapping(value = "/{requestId}")
  public ResponseEntity<Void> postBudget(@RequestBody BudgetDto budgetDto,
                                         @PathVariable Long requestId) {
    try {
      budgetService.saveBudget(requestId, budgetDto);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (Exception e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

  }

  @DeleteMapping("/{id}")
  public void deleteBudget(@PathVariable("id") Long id) {
    budgetService.deleteBudget(id);
  }

}
