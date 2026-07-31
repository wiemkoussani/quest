package com.africinvest.erp.controller.outlook;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.crm.ContactGridDto;
import com.africinvest.erp.service.outlook.IOutlookContactConflictResolverService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/outlook-contact-conflict-resolver")
public class OutlookContactConflictResolverController {

  private final IOutlookContactConflictResolverService outlookContactConflictResolverService;


  @PostMapping(value = "/merge/{firstContactId}/{conflictContactId}")
  public void merge(@PathVariable Long firstContactId, @PathVariable Long conflictContactId,
      @RequestBody Map<String, Boolean> conflictContactAttributes) {
    outlookContactConflictResolverService.merge(firstContactId, conflictContactId,
        conflictContactAttributes);
  }

  @GetMapping(value = "/discard/first/{firstContactId}/{secondContactId}")
  public void discardFirst(@PathVariable Long firstContactId, @PathVariable Long secondContactId) {
    outlookContactConflictResolverService.discardFirst(firstContactId, secondContactId);
  }

  @GetMapping(value = "/keep/both/{firstContactId}/{secondContactId}")
  public void keepBoth(@PathVariable Long firstContactId, @PathVariable Long secondContactId) {
    outlookContactConflictResolverService.keepBoth(firstContactId, secondContactId);
  }

  @GetMapping(value = "/keep/first/{contactId}")
  public void keepFirst(@PathVariable Long contactId) {
    outlookContactConflictResolverService.keepFirst(contactId);
  }

  @GetMapping(value = "/contacts/conflicts/{contactId}")
  public ContactDto getConflictContact(@PathVariable Long contactId) {
    return outlookContactConflictResolverService.getConflictContact(contactId);
  }

  @GetMapping(value = "/contacts")
  public ResponseEntity<ResultListWrapper<ContactGridDto>> getContacts(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    return new ResponseEntity<>(
        outlookContactConflictResolverService.getContacts(page, itemPerPage), HttpStatus.OK);
  }
}
