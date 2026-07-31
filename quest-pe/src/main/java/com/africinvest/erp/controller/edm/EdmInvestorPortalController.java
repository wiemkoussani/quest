package com.africinvest.erp.controller.edm;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import com.africinvest.erp.dto.fund.FundDocumentDto;
import com.africinvest.erp.service.edm.IEdmInvestorPortalService;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/edm/inv-portal")
public class EdmInvestorPortalController {

  private final IEdmInvestorPortalService edmInvestorPortalService;


  @PostMapping(value = "/documents/download")
  public @ResponseBody ResponseEntity<Void> downloadPortalDocuments(HttpServletRequest request,
      HttpServletResponse response, @RequestBody ArrayList<Long> ids)
      throws ServletException, IOException {
    edmInvestorPortalService.downloadInvestorDocuments(request, response, ids);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/categories")
  public ResponseEntity<List<EdmCategoryDto>> getPortalFundsDocumentFolderTree() {

    return new ResponseEntity<>(edmInvestorPortalService.getCategories(),
        HttpStatus.OK);
  }

  @PostMapping(value = "/documents/filter")
  public ResponseEntity<ResultListWrapper<FundDocumentDto>> getPortalDocumentByPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortParam", required = false, defaultValue = "date") String sortParam,
      @RequestBody DocumentsFilterDto filters) {
    return new ResponseEntity<>(
        edmInvestorPortalService.getFundDocumentsByPage(page, itemPerPage, sortParam, filters), HttpStatus.OK);
  }

  @PostMapping(value = "/documents/global-filter")
  public ResponseEntity<ResultListWrapper<FundDocumentDto>> getPortalDocuments(
      @RequestBody DocumentsFilterDto filters) {
    return new ResponseEntity<>(
        edmInvestorPortalService.getFundDocuments(filters),
        HttpStatus.OK);
  }

}
