package com.africinvest.erp.controller.mailing;

import com.africinvest.erp.dto.mailing.MailTemplateDto;
import com.africinvest.erp.service.mailing.IMailTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/mail-templates")
public class MailTemplateController {

  private final IMailTemplateService mailTemplateService;

  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<MailTemplateDto> getTemplate(@PathVariable Long id) {
    ResponseEntity<MailTemplateDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {
      MailTemplateDto templateDto = mailTemplateService.getTemplate(id);
      return new ResponseEntity<>(templateDto, HttpStatus.OK);
    }
    return response;
  }

  @GetMapping(value = "/not-from-gallery/{type}")
  public ResponseEntity<List<MailTemplateDto>> getAllTemplatesNotGalleryByType(@PathVariable String type) {
    List<MailTemplateDto> templatesDto = mailTemplateService.getAllTemplatesNotGalleryByType(type);
    return new ResponseEntity<>(templatesDto, HttpStatus.OK);
  }

  @GetMapping(value = "/from-gallery/{type}")
  public ResponseEntity<List<MailTemplateDto>> getAllTemplatesFromGalleryByType(@PathVariable String type) {
    List<MailTemplateDto> templatesDto = mailTemplateService.getAllTemplatesFromGalleryByType(type);
    return new ResponseEntity<>(templatesDto, HttpStatus.OK);
  }


  @DeleteMapping(value = "/{id}")
  public void deleteTemplate(@PathVariable Long id) {
    mailTemplateService.deleteTemplate(id);
  }

  @PostMapping()
  public ResponseEntity<Void> addNewTemplate(@RequestBody MailTemplateDto templateDto) {
    mailTemplateService.addNewTemplate(templateDto);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

  @GetMapping(value = "/unlayer/")
  public ResponseEntity<List<MailTemplateDto>> getUnlayerTemplates() {
    return new ResponseEntity<>(mailTemplateService.getUnlayerTemplates(), HttpStatus.OK);
  }

  @PostMapping(value = "/json")
  public ResponseEntity<Void> importTemplateFromJson(@RequestBody MailTemplateDto templateDto) {
    mailTemplateService.importTemplateFromJson(templateDto);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

}
