package com.africinvest.erp.dto.forum;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.FileTypeEnum;
import com.africinvest.erp.enumerations.PostVisibilityEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostDto {

  private Long id;
  private String title;
  private String content;
  private Date dateTimeCreation;
  private CommentDto lastComment;
  private AIUserDto author;
  private DocumentDto document;
  private FileTypeEnum fileType;
  private List<AfricinvestEntityDto> tags = new ArrayList<AfricinvestEntityDto>();
  private boolean isCurrentUserFollowing;
  private PostVisibilityEnum visibility;
  private Long permissionLevel = 0L;
  private AfricinvestEntityDto fund;
  private Long dealId;
  private String dealName;
}
