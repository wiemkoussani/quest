package com.africinvest.erp.controller.edm;

import com.africinvest.erp.service.edm.IFileService;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.json.simple.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/file")
public class FileController {

  private final IFileService fileService;

  @GetMapping("/pptx/{id}")
  public ResponseEntity<byte[]> getFilePptx(@PathVariable Long id) throws IOException {
    return fileService.getFilePptx(id);
  }

  @GetMapping("/xlsx/json/{id}")
  public List<JSONObject> getFileXlsxAsJson(@PathVariable Long id)
      throws SQLException, IOException {
    return fileService.getFileXlsxAsJson(id);
  }
}
