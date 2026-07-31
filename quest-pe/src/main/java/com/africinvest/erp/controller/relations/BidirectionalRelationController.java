package com.africinvest.erp.controller.relations;

import com.africinvest.erp.dto.relations.BidirectionalRelationDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.service.relations.IBidirectionalRelationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/bidirectional-relations")
public class BidirectionalRelationController {

  private final IBidirectionalRelationService bidirectionalRelationService;


  @PostMapping()
  public ResponseEntity<BidirectionalRelationDto> addRelation(
      @RequestBody BidirectionalRelationDto bidirectionalRelationDto) {
    return new ResponseEntity<>(
        bidirectionalRelationService.addRelation(bidirectionalRelationDto),
        HttpStatus.CREATED
    );
  }

  @GetMapping("/entity/{entityId}")
  public ResponseEntity<List<DynamicLinkDto>> getBidirectionalRelationsByEntityId(
      @PathVariable Long entityId) {
    return new ResponseEntity<>(
        bidirectionalRelationService.getBidirectionalRelationsByEntityId(entityId),
        HttpStatus.OK
    );
  }

  @GetMapping("/{relationId}")
  public ResponseEntity<BidirectionalRelationDto> getBidirectionalRelationsByRelationId(
      @PathVariable Long relationId) {
    return new ResponseEntity<>(
        bidirectionalRelationService.getBidirectionalRelationsByRelationId(relationId),
        HttpStatus.OK
    );
  }

  @GetMapping("/{relationId}/revision/{revisionId}")
  public ResponseEntity<BidirectionalRelationDto> getBidirectionalRelationsByRelationId(
      @PathVariable Long relationId,
      @PathVariable Integer revisionId
  ) {
    return new ResponseEntity<>(
        bidirectionalRelationService.getBidirectionalRelationsAtSpecificRevisionId(
            relationId,
            revisionId
        ),
        HttpStatus.OK
    );
  }

  @DeleteMapping("/{relationId}")
  public ResponseEntity<Void> deleteRelationById(
      @PathVariable Long relationId) {

    bidirectionalRelationService.deleteRelation(relationId);
    return new ResponseEntity<Void>(HttpStatus.OK);
  }
}
