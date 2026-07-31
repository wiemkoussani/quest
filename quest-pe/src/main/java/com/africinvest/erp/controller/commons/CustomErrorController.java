package com.africinvest.erp.controller.commons;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CustomErrorController implements ErrorController {

  @RequestMapping("/error")
  public ResponseEntity<Map<String, Object>> handleError(HttpServletRequest request) {
    Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
    Exception exception = (Exception) request.getAttribute("jakarta.servlet.error.exception");

    Map<String, Object> body = new HashMap<>();
    body.put("status", statusCode != null ? statusCode : 500);
    body.put("error", exception != null ? exception.getMessage() : "Unknown error");
    body.put("timestamp", new Date());

    return ResponseEntity.status(statusCode != null ? statusCode : 500).body(body);
  }
}
