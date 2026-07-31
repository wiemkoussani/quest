package com.africinvest.erp.controller.mailing;

import com.africinvest.erp.dto.mailing.ContactMassMailDto;
import com.africinvest.erp.dto.mailing.MailTemplateDto;
import com.africinvest.erp.dto.mailing.MailingMergeTagsDto;
import com.africinvest.erp.service.Crm.IContactService;
import com.africinvest.erp.service.mailing.IMailTemplateService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/mail-merge-tags")
public class MailingMergeTagsController {

  private final IMailingMergeTagsService mergeTagsService;
  private final IContactService contactService;
  private final IMailTemplateService templateService;


  @GetMapping()
  public ResponseEntity<List<MailingMergeTagsDto>> getMailingMergeTagsDto() {
    List<MailingMergeTagsDto> mergeTagsDto = mergeTagsService.getAllMergeTagsDto();
    return new ResponseEntity<>(mergeTagsDto, HttpStatus.OK);
  }

  @PostMapping(value = "/{templateId}")
  public ResponseEntity<List<String>> addMergeTagsToBody(@PathVariable Long templateId,
                                                         @RequestBody Long contactId) {
    MailTemplateDto template = templateService.getTemplate(templateId);
    String mailBody = template.getHtmlData();
    ContactMassMailDto contact = contactService.getContactForMassMailById(contactId);
    String mailBodyAfterReplacement = mergeTagsService.addMergeTags(mailBody, contact);
    List<String> list = new ArrayList<>();
    list.add(mailBodyAfterReplacement);
    return new ResponseEntity<>(list, HttpStatus.OK);
  }
}
