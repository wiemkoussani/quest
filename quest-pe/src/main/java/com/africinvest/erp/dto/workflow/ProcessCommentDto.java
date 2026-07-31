package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessCommentDto {

  Long id;

  String content;

  Long parentCommentId;

  Long stepId;

  Long artifactId;

  AIUserDto userDto;

  Date date;

  String type;
  List<ProcessCommentReplyDto> replies = new ArrayList<>();
  private String userGhost;
}
