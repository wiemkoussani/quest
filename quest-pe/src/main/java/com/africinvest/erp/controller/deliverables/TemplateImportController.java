package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.impl.importExcel.TemplateDataImportTask;
import com.africinvest.erp.service.importExcel.IMetricTemplateInstanceDataImportService;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/templates")
public class TemplateImportController {

  private final SessionBean sessionBean;
  private final IMetricTemplateInstanceDataImportService templateDataImportService;
  @Value("${application.temporaryFileImport}")
  private String importPath;


  @PostMapping(value = "/import/template-data/{category}")
  public void importDealAndCompany(MultipartHttpServletRequest request,
      HttpServletResponse response,
      @PathVariable String category) throws IOException {
    Iterator<String> itr = request.getFileNames();
    while (itr.hasNext()) {
      AIUser user = sessionBean.getUser();
      MultipartFile mpf = request.getFile(itr.next());
      String filePath = importPath + mpf.getOriginalFilename();
      File file = new File(filePath);
      mpf.transferTo(file);
      TemplateDataImportTask templateDataImportTask = new TemplateDataImportTask(file, user,
          templateDataImportService, category);
      Thread thread = new Thread(templateDataImportTask);
      thread.start();
    }
  }

}
