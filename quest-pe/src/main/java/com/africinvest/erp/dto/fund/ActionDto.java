package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.commons.CommentDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ActionDto {

  private Long actionDate;

  private Long id;

  private String comment;

  private List<CommentDto> comments;

  private String note;

  private List<AIUserDto> owners;

  private float progress;

  public ActionDto() {
    super();
    this.comments = new ArrayList<CommentDto>();
    this.owners = new ArrayList<AIUserDto>();
  }
}
