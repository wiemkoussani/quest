package com.africinvest.erp.controller.crm;

import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.service.Crm.IContactLinksService;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/contacts/links")
public class ContactLinksController {

  private final IContactLinksService contactLinksService;


  @GetMapping(value = "/{id}")
  public ResponseEntity<Set<DynamicLinkDto>> getAllContactLinks(@PathVariable Long id) {
    return new ResponseEntity<>(contactLinksService.getAllContactLinks(id, null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{id}/revision/{revisionId}")
  public ResponseEntity<Set<DynamicLinkDto>> getAllContactLinksAtSpecificRevision(
      @PathVariable Long id,
      @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        contactLinksService.getAllContactLinks(id, revisionId),
        HttpStatus.OK);
  }
}
