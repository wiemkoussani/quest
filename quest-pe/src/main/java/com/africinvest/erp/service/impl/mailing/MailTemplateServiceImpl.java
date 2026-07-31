package com.africinvest.erp.service.impl.mailing;

import com.africinvest.erp.converters.mappers.mailing.MailTemplateMapper;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.dto.mailing.MailTemplateDto;
import com.africinvest.erp.enumerations.MailingTagsTypeEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.mailing.MailingMergeTagsRepository;
import com.africinvest.erp.service.mailing.IMailTemplateService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MailTemplateServiceImpl implements IMailTemplateService {

  private static final String API_KEY = "ZEbWcAV8NrJry8yXTzGFq2ZAiuTLp8hJOMDANFzPwq0iZWuBQXDxLOswjDau4kRv";
  public static final int AUTH_LENGTH_THRESHOLD = 1024;
  private final MailTemplateRepository mailTemplateRepository;
  private final MailTemplateMapper mailTemplateMapper;
  private final MailingMergeTagsRepository mailingMergeTagsRepository;

  @Override
  @Transactional
  public List<MailTemplateDto> getAllTemplatesNotGalleryByType(String type) {
    List<MailTemplate> mailTemplates = mailTemplateRepository.findMailTemplateByIsGalleryFalseAndAndRelatedTo(MailingTemplateRelatedToEnum.valueOf(type));
    return mailTemplateMapper.mailTemplateListToMailTemplateDtoList(mailTemplates);
  }

  @Override
  @Transactional
  public List<MailTemplateDto> getAllTemplatesFromGalleryByType(String type) {
    List<MailTemplate> mailTemplates = mailTemplateRepository.findMailTemplateByIsGalleryTrueAndAndRelatedTo(MailingTemplateRelatedToEnum.valueOf(type));
    List<MailTemplateDto> mailTemplatesDto = mailTemplateMapper.mailTemplateListToMailTemplateDtoList(mailTemplates);
    mailTemplatesDto.forEach(mailTemplateDto -> {
      try {
        mailTemplateDto.setImageUrl(MailTemplateUtils.convertHtmlToImage(mailTemplateDto.getHtmlData()));
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
    });
    return mailTemplatesDto;
  }

  @Override
  @Transactional
  public MailTemplateDto getTemplate(Long id) {
    MailTemplate template = mailTemplateRepository.getReferenceById(id);
    return mailTemplateMapper.mailTemplateToMailTemplateDto(template);
  }

  @Override
  @Transactional
  public void addNewTemplate(MailTemplateDto templateDto) {
    MailTemplate mailTemplate = mailTemplateMapper.mailTemplateDtoToMailTemplate(templateDto);
    if (templateDto.getRelatedTo().equals(MailingTemplateRelatedToEnum.CUSTOMIZED)) {
      mailTemplate.setMergeTags(this.getContactMassMailMergeTags());
    }
    mailTemplateRepository.save(mailTemplate);
  }

  @Override
  @Transactional
  public void deleteTemplate(Long templateId) {
    boolean exists = mailTemplateRepository.existsById(templateId);
    if (!exists) {
      throw new IllegalStateException("Template with id " + templateId + " does not exist");
    }
    mailTemplateRepository.deleteById(templateId);
  }

  @Override
  public List<MailTemplateDto> getUnlayerTemplates() {
    String auth = API_KEY + ":";
    String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
    String responseBody = "";
    List<MailTemplateDto> templates = new ArrayList<>();
    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", "Basic " + encodedAuth.substring(0, Math.min(AUTH_LENGTH_THRESHOLD, encodedAuth.length())));

    RestTemplate restTemplate = new RestTemplate();
    String url = "https://api.unlayer.com/v1/templates";

    HttpEntity<String> entity = new HttpEntity<>(headers);

    try {
      ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

      responseBody = response.getBody();


      if (responseBody != null && responseBody.contains("\"success\":true")) {
        JsonNode rootNode = new ObjectMapper().readTree(responseBody);
        JsonNode dataNode = rootNode.path("data");

        for (JsonNode templateNode : dataNode) {
          MailTemplateDto templateDto = new MailTemplateDto();
          templateDto.setName(templateNode.path("name").asText());
          templateDto.setJsonData(templateNode.path("design").toString());
          templateDto.setHtmlData(MailTemplateUtils.convertJsonToHtml(templateNode.path("design").toString()));
          templateDto.setId(templateNode.path("id").asLong());
          templateDto.setImageUrl(MailTemplateUtils.convertHtmlToImage(templateDto.getHtmlData()));
          templates.add(templateDto);
        }

      }

    } catch (HttpClientErrorException e) {
      System.err.println("Error loading template: " + e.getMessage());
    } catch (JsonMappingException e) {
      throw new RuntimeException(e);
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    } catch (IOException e) {
      throw new RuntimeException(e);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    return templates;
  }

  @Override
  public void importTemplateFromJson(MailTemplateDto templateDto) {
    MailTemplate mailTemplate = mailTemplateMapper.mailTemplateDtoToMailTemplate(templateDto);
    mailTemplate.setHtmlData(MailTemplateUtils.convertJsonToHtml(mailTemplate.getJsonData()));
    mailTemplate.setMergeTags(this.getContactMassMailMergeTags());
    mailTemplateRepository.save(mailTemplate);
  }

  private List<MailingMergeTags> getContactMassMailMergeTags() {
    return mailingMergeTagsRepository.findByType(MailingTagsTypeEnum.ContactMassMailDto);
  }

}
