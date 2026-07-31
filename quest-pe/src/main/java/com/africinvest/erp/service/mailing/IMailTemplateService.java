package com.africinvest.erp.service.mailing;

import com.africinvest.erp.dto.mailing.MailTemplateDto;

import java.util.List;

public interface IMailTemplateService {

  public List<MailTemplateDto> getAllTemplatesNotGalleryByType(String type);

  public List<MailTemplateDto> getAllTemplatesFromGalleryByType(String type);

  public MailTemplateDto getTemplate(Long id);

  public void addNewTemplate(MailTemplateDto template);

  public void deleteTemplate(Long templateId);

  List<MailTemplateDto> getUnlayerTemplates();

  void importTemplateFromJson(MailTemplateDto templateDto);
}
