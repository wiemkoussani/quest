package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.commons.CommentDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ActionAgentDto {

  @JsonFormat(shape = com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
  private Date actionDate;

  private String comment;

  private List<CommentDto> comments;

  private String note;

  private float progress;

  public ActionAgentDto() {
    super();
    this.comments = new ArrayList<CommentDto>();
  }
}
