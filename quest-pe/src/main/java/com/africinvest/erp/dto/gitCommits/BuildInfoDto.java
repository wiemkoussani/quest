package com.africinvest.erp.dto.gitCommits;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BuildInfoDto {

  private Long id;
  private String tags;
  private String closestTagCommitCount;
  private String buildVersion;
  private String branch;
  private String buildHost;
  private String buildUserEmail;
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
  private Date buildTime;
  private String buildUsername;

  private String closestTagName;
  private boolean isDirty;
  private List<GitCommitInfoDto> commits = new ArrayList<>();
  private String title;
  private String description;
  private boolean isVisibleForClient;

}
