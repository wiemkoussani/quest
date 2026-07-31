package com.africinvest.erp.controller.DynamicLink;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.dynmicLink.DynamicCategoryDto;
import com.africinvest.erp.dto.relations.*;
import com.africinvest.erp.service.DynamicLink.IUserDynamicLinkService;
import com.africinvest.erp.service.relations.IDynamicLinkService;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/dynamic-links")
@AllArgsConstructor
public class dynamicLinkController {

  private final IDynamicLinkService dynamicLinkService;
  private final IUserDynamicLinkService IUserDynamicLinkService;

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<DynamicRelationDto>> getDynamicLinks(
      @RequestParam(name = "entityId") long entityId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody(required = false) DynamicRelationDto filter) {

    return dynamicLinkService.getDynamicLinks(
        entityId, filter, page, itemPerPage, sortField, order, groupByField, searchTerm);
  }

  @PostMapping(value = "/investor/page")
  public ResponseEntity<ResultListWrapper<DynamicRelationDto>> getDynamicLinks(
      @RequestParam(name = "entityId") long entityId,
      @RequestParam(name = "investorId") long investorId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody(required = false) DynamicRelationDto filter) {

    return dynamicLinkService.getDynamicLinks(
        entityId,
        investorId,
        filter,
        page,
        itemPerPage,
        sortField,
        order,
        groupByField,
        searchTerm);
  }

  @GetMapping("categories/all")
  public ResponseEntity<List<DynamicCategoryDto>> getAllCategories() {
    return dynamicLinkService.getAllCategories();
  }

  @PutMapping
  public void updateDynamicLinks(@RequestBody DynamicLinkDto dynamicLinkDto) {
    this.dynamicLinkService.updateDynamicLink(dynamicLinkDto);
  }

  @GetMapping("{entityId}")
  public List<DynamicRelationDto> getDynamicLinksByEntity(@PathVariable long entityId) {
    return dynamicLinkService.findAllLinksBySummaryId(entityId);
  }

  @GetMapping("entity-related")
  public ResponseEntity<EntityRelatedDto> getEntityRelated(
      @RequestParam long dynamicLinkId, @RequestParam boolean isBidirectional) {
    EntityRelatedDto entityRelated =
        this.dynamicLinkService.getEntityRelated(dynamicLinkId, isBidirectional);
    if (entityRelated == null) {
      return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    return new ResponseEntity<>(entityRelated, HttpStatus.OK);
  }

  @PostMapping("/user/{userId}")
  public ResponseEntity<ResultListWrapper<DynamicRelationDto>> getUserDynamicLinks(@PathVariable long userId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestBody UserDynamicLinkFilter filter) {
    return new ResponseEntity<>(IUserDynamicLinkService.getUserDynamicLinksPage(userId, page, itemPerPage, filter), HttpStatus.OK);
  }

  @PutMapping("/user")
  public void updateUserDynamicLinks(@RequestBody DynamicLinkDto dynamicLinkDto) {
    this.dynamicLinkService.updateUserDynamicLink(dynamicLinkDto);
  }

  @GetMapping("/parameters/types")
  public ResponseEntity<DynamicLinkParametersDto> getEntityTypes() {
    return new ResponseEntity<>(
        dynamicLinkService.getDynamicLinkParameters(), HttpStatus.OK);
  }
}
