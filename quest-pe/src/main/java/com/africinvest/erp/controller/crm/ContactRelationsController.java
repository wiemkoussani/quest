package com.africinvest.erp.controller.crm;

import com.africinvest.erp.dto.crm.RelationDto;
import com.africinvest.erp.service.Crm.IContactRelationsService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/contacts/relations")
public class ContactRelationsController {

  private final IContactRelationsService contactRelationsService;


  @PostMapping(value = "/related")
  public ResponseEntity<List<RelationDto>> findRelationsByOwner(@RequestBody Long relationOwner) {
    return new ResponseEntity<>(contactRelationsService.getRelationsByOwner(relationOwner), HttpStatus.OK);
  }

  @PostMapping()
  public RelationDto saveRelation(@RequestBody RelationDto relation, @RequestParam Long owner) {
    return contactRelationsService.saveRelation(relation, owner);
  }

  @DeleteMapping(value = "/{id}")
  @PreAuthorize(value = "hasPermission(#user,'AddContact')")
  public void deleteRelationContact(@PathVariable Long id) {
    contactRelationsService.deleteRelationContact(id);
  }
}
