package com.africinvest.erp.controller.commons;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.dto.dashboard.DashboardLayoutDto;
import com.africinvest.erp.dto.dashboard.DashboardLayoutIdNameDto;
import com.africinvest.erp.dto.dashboard.SelectedFilterDto;
import com.africinvest.erp.service.Dashboard.DashboardLayoutService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/erp/dashboard-layouts")
public class DashboardLayoutController {

  private final SessionBean sessionBean;

  private final DashboardLayoutService dashboardLayoutService;


  @PostMapping()
  public DashboardLayoutDto saveDashboardLayout(
      @RequestBody DashboardLayoutDto dashboardLayoutDto) {
    return dashboardLayoutService.saveDashboardLayout(dashboardLayoutDto, sessionBean.getUser());
  }

  @GetMapping("/all")
  public List<DashboardLayoutDto> getDashboardsLayoutsList() {
    return dashboardLayoutService.getDashboardsLayoutsList(sessionBean.getUser());
  }

  @GetMapping("/all/id-name")
  public List<DashboardLayoutIdNameDto> getDashboardsLayoutsIdNameList() {
    return dashboardLayoutService.getDashboardsLayoutsIdNameList(sessionBean.getUser());
  }

  @GetMapping("/{id}")
  public DashboardLayoutDto getDashboardLayoutById(@PathVariable Long id) {
    return dashboardLayoutService.getDashboardLayoutById(sessionBean.getUser(), id);
  }

  @GetMapping("/filter/{id}")
  public ResponseEntity<SelectedFilterDto> getSelectedFilterDto(@PathVariable Long id) {
    return new ResponseEntity<>(dashboardLayoutService.getSelectedFilterDto(id), HttpStatus.OK);
  }

  @PutMapping()
  public ResponseEntity<DashboardLayoutDto> updateDashboardLayout(
      @RequestBody DashboardLayoutDto dashboardLayoutDto) {
    return new ResponseEntity<>(dashboardLayoutService.updateDashboardLayout(dashboardLayoutDto),
        HttpStatus.OK);
  }

  @DeleteMapping("/{id}")
  public boolean getDashboardLayout(@PathVariable Long id) {
    return dashboardLayoutService.deleteDashboardLayout(id);
  }


}
