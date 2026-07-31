package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.deal.DealShortcutDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Deal.IDealShortcutService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deals/shortcut")
public class DealShortcutController {

  private final IDealShortcutService dealShortcutService;


  @GetMapping()
  public ResponseEntity<DealShortcutDto> getDealShortcut(
      @RequestParam(name = "id", required = true) Long dealId) {
    try {
      return new ResponseEntity<>(dealShortcutService.getDealShortcut(dealId, null),
          HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{id}/revision/{revisionNumber}")
  public ResponseEntity<DealShortcutDto> getDealShortcutAudit(
      @PathVariable(name = "id") Long dealId,
      @PathVariable(name = "revisionNumber") Integer revisionNumber) {
    try {
      return new ResponseEntity<>(
          dealShortcutService.getDealShortcut(dealId, revisionNumber), HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping()
  public ResponseEntity<DealShortcutDto> postDealDetails(
      @RequestBody DealShortcutDto dealShortcutDto) {
    try {
      return new ResponseEntity<>(dealShortcutService.saveDealShortCut(dealShortcutDto),
          HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }
}
