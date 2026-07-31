package com.africinvest.erp.controller.searchHistory;

import com.africinvest.erp.service.searchHistory.ISavedHistory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/search/history")
@RequiredArgsConstructor
public class SearchHistoryController {

  private final ISavedHistory savedHistory;
  
  @GetMapping
  public ResponseEntity<List<Object>> getLastSavedHistory() {
    return new ResponseEntity<>(this.savedHistory.getAllSearchHistory(),HttpStatus.OK) ; 
  }
  @PostMapping
  public void saveNewSearch(@RequestParam String entityType, 
                                                    @RequestParam Long entityId,@RequestBody Object body) {
      this.savedHistory.saveSearchForEntity(entityId, entityType); 
  }
  
}
