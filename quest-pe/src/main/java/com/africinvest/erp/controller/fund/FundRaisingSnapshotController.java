package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.fundRaising.FundRaisingFilterDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingSnapshotDto;
import com.africinvest.erp.service.Fund.IFundRaisingSnapshotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/fund-raisings/snapshots")
public class FundRaisingSnapshotController {

  private final IFundRaisingSnapshotService fundRaisingSnapshotService;

  @GetMapping()
  public ResponseEntity<LinkedHashMap<String, List<FundRaisingSnapshotDto>>> getFundRaisingSnapshots(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "10") int itemPerPage) {
    return new ResponseEntity<>(
        fundRaisingSnapshotService.getFundRaisingSnapshots(page, itemPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/status")
  public ResponseEntity<List<FundRaisingSnapshotDto>> getFundRaisingSnapshotByStatus(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "10") int itemPerPage,
      @RequestParam(name = "status", required = true) Long parameterId) {
    return new ResponseEntity<>(
        fundRaisingSnapshotService.getFundRaisingStatusSnapshots(page, itemPerPage, parameterId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/filter")
  public ResponseEntity<LinkedHashMap<String, List<FundRaisingSnapshotDto>>> getFilteredFundRaisingSnapshotss(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "10") int itemsPerPage,
      @RequestBody FundRaisingFilterDto filter) {
    return new ResponseEntity<>(
        fundRaisingSnapshotService.getFilteredFundRaisingSnapshots(filter, page, itemsPerPage),
        HttpStatus.OK);
  }

  @PostMapping(value = "/status/filter")
  public ResponseEntity<List<FundRaisingSnapshotDto>> getFundRaisingFilteredSnapshotByStatus(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "10") int itemPerPage,
      @RequestParam(name = "status", required = true) Long parameterId,
      @RequestBody FundRaisingFilterDto filter) {
    return new ResponseEntity<>(
        fundRaisingSnapshotService.getFundRaisingStatusFilteredSnapshots(filter, page, itemPerPage,
            parameterId),
        HttpStatus.OK);
  }
}
