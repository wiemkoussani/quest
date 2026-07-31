package com.africinvest.erp.controller.document;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.ExcessFileSize;
import com.africinvest.erp.exception.NotAllowedFileContentType;
import com.africinvest.erp.service.document.IDocumentService;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;


@Controller
@RequiredArgsConstructor
@RequestMapping("/erp/files")
public class FileUploaderController {

  private final IDocumentService documentService;

  @PostMapping("/upload/{isPrivate}")
  public @ResponseBody ResponseEntity<DocumentDto> multipleFileUpload(
      @PathVariable Boolean isPrivate,
      @RequestParam(name = "isAsync", required = false, defaultValue = "true") boolean isAsync,
      MultipartHttpServletRequest request,
      HttpServletResponse response) {
    try {
      DocumentDto document = documentService.uploadDocument(request, response, isPrivate, isAsync);
      return new ResponseEntity<>(document, HttpStatus.ACCEPTED);
    } catch (NotAllowedFileContentType e) {
      // Wrong file type
      return new ResponseEntity<>(null, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    } catch (ExcessFileSize e) {
      // Wrong file size
      return new ResponseEntity<>(null, HttpStatus.NOT_ACCEPTABLE);
    } catch (IllegalArgumentException e) {
      // Validation errors (file size, empty files, etc.)
      return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
    } catch (IOException e) {
        if ("FILE_TOO_LARGE".equals(e.getMessage())) {
            return new ResponseEntity<>(HttpStatus.PAYLOAD_TOO_LARGE);
        }
      // File processing errors
      return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }
}
