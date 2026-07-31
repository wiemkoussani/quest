package com.africinvest.erp.controller.savedSearch;

import com.africinvest.erp.dto.savedSearch.SavedSearchDto;
import com.africinvest.erp.dto.savedSearch.SavedSearchViewDto;
import com.africinvest.erp.service.savedSearch.ISavedSearchService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/erp/saved-search")
public class SavedSearchController {

  private final ISavedSearchService savedSearchService;

  @PostMapping
  public ResponseEntity<Long> saveSearchForClient(
      @RequestBody SavedSearchViewDto savedSearchViewDto) {
    Long savedSearchId = this.savedSearchService.saveSearchForClient(savedSearchViewDto);
    return savedSearchId.equals(-1L)
        ? new ResponseEntity<>(HttpStatus.NO_CONTENT)
        : new ResponseEntity<>(savedSearchId, HttpStatus.OK);
  }

  @GetMapping("/all")
  public ResponseEntity<List<SavedSearchDto>> getSavedSearchForSpecificType(
      @RequestParam String savedSearchType) {
    List<SavedSearchDto> savedSearchList =
        this.savedSearchService.getAllSavedSearchOfSpecificType(savedSearchType);

    return savedSearchList == null
        ? new ResponseEntity<>(HttpStatus.BAD_REQUEST)
        : new ResponseEntity<>(savedSearchList, HttpStatus.OK);
  }

  @DeleteMapping
  public void deleteSavedSearch(@RequestParam Long savedSearchId) {
    this.savedSearchService.deleteSavedSearchById(savedSearchId);
  }
  @PutMapping
  public ResponseEntity<Void> updateSavedSearch(@RequestParam Long savedSearchId,@RequestBody SavedSearchViewDto savedSearchViewDto){
    this.savedSearchService.updateSavedSearchWithId(savedSearchId, savedSearchViewDto);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
  }
}
  