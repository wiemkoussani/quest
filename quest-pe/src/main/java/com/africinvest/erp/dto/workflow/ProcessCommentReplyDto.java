package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessCommentReplyDto {

  Long id;

  String content;

  Long parentCommentId;

  Long stepId;

  Long artifactId;

  AIUserDto userDto;

  AIUserDto repliedTo;

  Date date;

  String userGhost;

  private String repliedToGhost;
}
