package com.africinvest.erp.service.edm;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import com.africinvest.erp.dto.fund.FundDocumentDto;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public interface IEdmInvestorPortalService {
  public void downloadInvestorDocuments(HttpServletRequest request, HttpServletResponse response,
                                        ArrayList<Long> ids)
      throws ServletException, IOException;

  public List<EdmCategoryDto> getCategories();

  public ResultListWrapper<FundDocumentDto> getFundDocumentsByPage(int page, int itemPerPage,
                                                                   String sortParam,
                                                                   DocumentsFilterDto filters);

  public ResultListWrapper<FundDocumentDto> getFundDocuments(DocumentsFilterDto filters);

}
