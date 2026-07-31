package com.africinvest.erp.service.impl.document;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Tag;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.EdmCategory;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.RoleTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Commons.ITagService;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class DocumentsUtilsService {

  public static final int DAYS_IN_A_WEEK = 7;
  public static final int DAYS_IN_A_MONTH = 30;
  public static final int DAYS_IN_YEAR = 365;
  private final DocumentRepository documentRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final AIUserRepository aiuserRepository;
  private final DocumentMapper documentMapper;
  private final SessionBean sessionBean;
  private final ITagService tagService;

  public void setDocumentRelatedToField(DocumentDto documentDto, Document[] document) {
    Set<AfricinvestEntitySummary> relatedToList = new HashSet<>();
    List<Tag> tagList = new ArrayList<>();
    for (AfricinvestEntityDto africinvestEntityDto : documentDto.getRelatedTo()) {
      if (africinvestEntityDto.getType() != null && africinvestEntityDto.getId() != null) {
        AfricinvestEntitySummary fundEntity = africinvestEntitySummaryRepository.findById(
            africinvestEntityDto.getId()).orElse(null);
        relatedToList.add(fundEntity);
      }
      if (africinvestEntityDto.getId() == null || africinvestEntityDto.getId() == 0) {
        tagList.add(new Tag(africinvestEntityDto.getName()));
      } else {
        relatedToList.add(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntitySummary(africinvestEntityDto));
      }
    }
    relatedToList.addAll(tagService.saveTags(tagList));
    document[0].setRelatedTo(relatedToList);
  }

  public void saveDocumentConfig(Document[] fundDocument,
      FundDocumentAccessConfig fundDocumentAccessConfig) {
    fundDocumentAccessConfig.getCategories().forEach(e -> {
      List<AIUser> users = new ArrayList<>();
      if (e.getRoles() != null) {
        List<Role> roleList = new ArrayList<>();
        e.getRoles().forEach(r -> {
          roleList.add(r);
          getUsersByDynamicRole(r).forEach(user -> {
            if (e.getBlackListUsers() != null && !e.getBlackListUsers().contains(user)) {
              users.add(user);
            }
          });
        });
        if (fundDocument[0].getCategories().stream().anyMatch(edmCategory -> edmCategory.getId().equals(e.getCategory().getId()))) {
          fundDocument[0].setAuthorizedRoles(roleList);
          fundDocument[0] = documentRepository.save(fundDocument[0]);
        }
      }
      if (e.getWhiteListUsers() != null) {
        users.addAll(e.getWhiteListUsers());
      }
      if (fundDocument[0].getCategories() != null && !fundDocument[0].getCategories().isEmpty()
          && fundDocument[0].getCategories().stream().anyMatch(edmCategory -> edmCategory.getId().equals(e.getCategory().getId()))) {
        fundDocument[0].setAuthorizedUsers(users);
        fundDocument[0].setBlackListedUsers(new ArrayList<>(e.getBlackListUsers()));
      } else {
        List<AIUser> authorizedUsers = new ArrayList<>();
        authorizedUsers.add(fundDocument[0].getOwner());
        fundDocument[0].setAuthorizedUsers(authorizedUsers);
      }
    });
  }

  public List<AIUser> getUsersByDynamicRole(Role role) {
    List<AIUser> usersByRole = new ArrayList<>();
    if (role.getRoleType().equals(RoleTypeEnum.STATIC)) {
      usersByRole = aiuserRepository.findAllActiveUsersByStaticRole(role.getId());
    } else {
      Role dynamicRole = role;
      List<Long> officeIds = dynamicRole.getOffices().stream().mapToLong(r -> r.getId()).boxed()
          .collect(Collectors.toList());
      List<Long> roleIds = dynamicRole.getRoles().stream().mapToLong(r -> r.getId()).boxed()
          .collect(Collectors.toList());
      List<Long> fundIds = dynamicRole.getFunds().stream().mapToLong(r -> r.getId()).boxed()
          .collect(Collectors.toList());
      List<Long> dealIds = dynamicRole.getDeals().stream().mapToLong(r -> r.getId()).boxed()
          .collect(Collectors.toList());
      List<Long> positionIds = dynamicRole.getPositions().stream().mapToLong(r -> r.getId()).boxed()
          .collect(Collectors.toList());
      if (!officeIds.isEmpty() || !fundIds.isEmpty() || !roleIds.isEmpty() || !dealIds.isEmpty()
          || !positionIds.isEmpty()) {
        usersByRole = (List<AIUser>) aiuserRepository.findAuthorizedUsersByRoleCriteria(officeIds,
            fundIds, roleIds, dealIds, positionIds).getResults();
      }
    }
    return usersByRole;
  }

  public LocalDate toLocalDate(Date date) {
    LocalDate localDate = LocalDate.ofInstant(date.toInstant(), ZoneId.systemDefault());
    return localDate;
  }

  public List<DocumentDto> getDocumentDtoList(List<Document> documents,
      FundDocumentAccessConfig fundDocumentAccessConfig) {
    List<EdmCategory> fundDocumentAccessConfigCategories = new ArrayList<>();
    List<DocumentDto> documentsDto = new ArrayList<>();
    AIUser aiUser = sessionBean.getUser();
    boolean isSuperAdmin = false;
    Long currentUserId = aiUser.getId();
    Long id = aiuserRepository.countByIdAndSuperAdminTrue(currentUserId);
    if (id > 0) {
      isSuperAdmin = true;
    }
    List<EdmCategory> allAuthCategories = new ArrayList<>();
    if (fundDocumentAccessConfig != null) {
      fundDocumentAccessConfig.getCategories().forEach(cat -> {
        fundDocumentAccessConfigCategories.add(cat.getCategory());
        if (cat.getWhiteListUsers().contains(aiUser)) {
          allAuthCategories.add(cat.getCategory());
        }
        cat.getRoles().forEach(role -> {
          if (getUsersByDynamicRole(role).contains(aiUser) && !cat.getBlackListUsers()
              .contains(aiUser)) {
            allAuthCategories.add(cat.getCategory());
          }
        });
      });
    }
    for (Document document : documents) {
      AtomicBoolean exist = new AtomicBoolean(false);
      boolean fundDocumentAccessConfigContainsCategory = documents.stream()
          .flatMap(doc -> doc.getCategories().stream())
          .anyMatch(fundDocumentAccessConfigCategories::contains);

      document.getAuthorizedRoles().forEach(role -> {
        if (fundDocumentAccessConfig != null && (
            fundDocumentAccessConfig.getAuthRoles().contains(role)
                && !fundDocumentAccessConfig.getBlackList().contains(aiUser)) && (
            !fundDocumentAccessConfigContainsCategory
                || document.getCategories() == null || document.getCategories().isEmpty())) {
          exist.set(true);
        }
      });
      boolean allAuthContainsCategory = documents.stream()
          .flatMap(doc -> doc.getCategories().stream())
          .anyMatch(allAuthCategories::contains);

      if ((fundDocumentAccessConfig != null && fundDocumentAccessConfig.getWhiteList()
          .contains(aiUser) && !fundDocumentAccessConfigContainsCategory)
          || allAuthContainsCategory || exist.get() || aiUser.equals(
          document.getOwner()) || isSuperAdmin) {
        documentsDto.add(documentMapper.documentToDocumentDto(document));
      }
    }
    return documentsDto;
  }

  public Date setNextSent(Document document) {
    LocalDate remindDate;
    Long numberOfDays;
    if (isDocumentPeriodic(document)) {
      if (document.getNotifyMe() != null) {
        numberOfDays = convertDateToDays(document) - document.getNotifyMe();
      } else {
        numberOfDays = convertDateToDays(document);
      }
      remindDate = toLocalDate(document.getExpireDate());
      remindDate = remindDate.plusDays(numberOfDays);
      Date nextSent;
      nextSent = toDate(remindDate);
      return nextSent;
    } else {
      return new Date();
    }

  }

  public Long convertDateToDays(Document document) {
    Long numberOfDays = 0L;
    if (document.getDays() != null && document.getDays() != 0) {
      numberOfDays += document.getDays();
    }
    if (document.getWeeks() != null && document.getWeeks() != 0) {
      numberOfDays += document.getWeeks() * DAYS_IN_A_WEEK;
    }
    if (document.getMonths() != null && document.getMonths() != 0) {
      numberOfDays += document.getMonths() * DAYS_IN_A_MONTH;
    }
    if (document.getYears() != null && document.getYears() != 0) {
      numberOfDays += document.getYears() * DAYS_IN_YEAR;
    }
    return numberOfDays;
  }

  public boolean isDocumentPeriodic(Document document) {
    if (document.getDays() != null || document.getWeeks() != null || document.getMonths() != null
        || document.getYears() != null) {
      return true;
    }
    return false;
  }

  public Date toDate(LocalDate localDate) {
    ZonedDateTime zonedDateTime = localDate.atStartOfDay(ZoneId.systemDefault());
    Instant instant = zonedDateTime.toInstant();
    Date date = Date.from(instant);
    return date;
  }

  public String getMimeType(String fileName) {
    if (fileName == null || fileName.lastIndexOf('.') == -1) {
      return "application/octet-stream";
    }
    String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    return switch (extension) {
      case "pdf" -> "application/pdf";
      case "txt" -> "text/plain";
      case "xml" -> "text/xml";
      case "html", "htm" -> "text/html";
      case "json" -> "application/json";
      case "csv" -> "text/csv";
      case "odt" -> "application/vnd.oasis.opendocument.text";
      case "doc" -> "application/msword";
      case "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
      case "ods" -> "application/vnd.oasis.opendocument.spreadsheet";
      case "xls" -> "application/vnd.ms-excel";
      case "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
      case "odp" -> "application/vnd.oasis.opendocument.presentation";
      case "ppt" -> "application/vnd.ms-powerpoint";
      case "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation";
      case "jpeg", "jpg" -> "image/jpeg";
      case "png" -> "image/png";
      case "gif" -> "image/gif";
      case "bmp" -> "image/bmp";
      case "svg" -> "image/svg+xml";
      case "tif", "tiff" -> "image/tiff";
      default -> "application/octet-stream";
    };
  }
}
