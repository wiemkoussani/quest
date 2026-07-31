package com.africinvest.erp.dto.commons;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ICalItems {

  private Date startDate;

  private Date endDate;

  private String description;

  private String organizer;

  private String subject;

  private String location;

  private List<String> attendees = new ArrayList<String>();

  private long reminderAfter;

  private String uid;

  private Integer sequence;

  private boolean isCancelled;
}
