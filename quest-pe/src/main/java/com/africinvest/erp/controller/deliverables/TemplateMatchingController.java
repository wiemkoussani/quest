package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.TemplateMatchingDto;
import com.africinvest.erp.service.Deliverables.ITemplateMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/erp/matching")
public class TemplateMatchingController {

  private final ITemplateMatchingService templateMatchingService;


  @GetMapping
  ResponseEntity<ResultListWrapper<TemplateMatchingDto>> getTemplateMatchingPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage) {
    return ResponseEntity.ok(templateMatchingService.getPage(page, itemsPerPage));
  }

  @PostMapping
  ResponseEntity<TemplateMatchingDto> saveTemplateInstanceMatching(
      @RequestBody TemplateMatchingDto templateMatchingDto) {
    return new ResponseEntity<>(templateMatchingService.save(templateMatchingDto),
        HttpStatus.CREATED);
  }

  @GetMapping(value = "/check/exist")
  ResponseEntity<Boolean> checkTemplateExistence(
      @RequestParam(name = "firstTemplateInstanceId") Long firstTemplateInstanceId,
      @RequestParam(name = "secondTemplateInstanceId") Long secondTemplateInstanceId) {
    return ResponseEntity
        .ok(templateMatchingService.checkExistence(firstTemplateInstanceId,
            secondTemplateInstanceId));

  }
}
