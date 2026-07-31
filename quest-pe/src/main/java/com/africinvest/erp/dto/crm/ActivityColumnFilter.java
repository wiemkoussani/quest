package com.africinvest.erp.dto.crm;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivityColumnFilter {

  private Date endDate;

  private String externalParticipant;

  private List<String> notes;

  private String relatedTo;

  private Date startDate;

  private List<String> subjects;

  private List<String> types;

  public ActivityColumnFilter() {
    super();
    this.notes = new ArrayList<String>();
    this.subjects = new ArrayList<String>();
    this.types = new ArrayList<String>();
  }
}
