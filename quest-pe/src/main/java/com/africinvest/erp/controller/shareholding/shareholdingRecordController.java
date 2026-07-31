package com.africinvest.erp.controller.shareholding;

import com.africinvest.erp.dto.shareholding.ShareholdingEventDto;
import com.africinvest.erp.dto.shareholding.ShareholdingRecordDto;
import com.africinvest.erp.dto.shareholding.ShareholdingTableDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.shareholding.IShareholdingRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/shareholding/v2/records")
public class shareholdingRecordController {

  private final IShareholdingRecordService shareholdingRecordService;


  @PutMapping(value = "/{dealId}")
  public ResponseEntity<ShareholdingTableDto> editRecord(@PathVariable Long dealId,
      @RequestParam("entityType") String entityType,
      @RequestBody ShareholdingRecordDto shareholdingRecordDto) {
    try {
      return new ResponseEntity<>(
          shareholdingRecordService.editRecord(dealId, shareholdingRecordDto,
              AfricinvestEntityEnumType.valueOf(entityType)), HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PutMapping("/{dealId}/events/{eventId}")
  public ResponseEntity<ShareholdingTableDto> editAmount(@PathVariable Long dealId,
      @PathVariable Long eventId,
      @RequestParam("entityType") String entityType, @RequestBody ShareholdingEventDto eventReq) {
    try {
      return new ResponseEntity<>(shareholdingRecordService.editAmount(dealId, eventId, eventReq,
          AfricinvestEntityEnumType.valueOf(entityType)), HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
