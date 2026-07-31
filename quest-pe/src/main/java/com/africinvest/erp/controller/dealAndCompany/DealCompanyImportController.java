package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.Deal.IDealImport;
import com.africinvest.erp.service.impl.importExcel.DealImportTask;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;

@RestController
@RequestMapping("/erp/deal-companies/import")
public class DealCompanyImportController {

  final SessionBean sessionBean;

  private final IDealImport dealImport;

  @Value("${application.temporaryFileImport}")
  private String importPath;

  public DealCompanyImportController(SessionBean sessionBean, IDealImport dealImport) {
    this.sessionBean = sessionBean;
    this.dealImport = dealImport;
  }

  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'importPortfolioCompaniesFromExcel')")
  public void importDealAndCompany(MultipartHttpServletRequest request,
                                   HttpServletResponse response) throws IllegalStateException, IOException {
    Iterator<String> itr = request.getFileNames();
    MultipartFile mpf = null;
    while (itr.hasNext()) {
      AIUser user = sessionBean.getUser();
      mpf = request.getFile(itr.next());
      String filePath = importPath + mpf.getOriginalFilename();
      File convFile = new File(filePath);
      mpf.transferTo(convFile);
      DealImportTask contactImportTask = new DealImportTask(convFile, dealImport, user);
      Thread t = new Thread(contactImportTask);
      t.start();
    }
  }
}
