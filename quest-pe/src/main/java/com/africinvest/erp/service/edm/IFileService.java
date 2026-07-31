package com.africinvest.erp.service.edm;

import java.io.FileNotFoundException;
import java.sql.SQLException;
import java.util.List;
import org.json.simple.JSONObject;
import org.springframework.http.ResponseEntity;

public interface IFileService {

  ResponseEntity<byte[]> getFilePptx(Long id) throws FileNotFoundException;

  List<JSONObject> getFileXlsxAsJson(Long id) throws SQLException, FileNotFoundException;
}
