package com.africinvest.erp.dto.commons;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitmetReportingDto {

  private String name;
  private List<CommitmentChildReportingDto> childrens;

  public CommitmetReportingDto(String name) {
    this.name = name;
    this.childrens = new ArrayList<>();
  }

  public CommitmetReportingDto(String name, List<CommitmentChildReportingDto> childrens) {
    this.name = name;
    this.childrens = childrens;
  }

  public void addChild(CommitmentChildReportingDto commitmentChildReportingDto) {
    this.childrens.add(commitmentChildReportingDto);
  }

}
