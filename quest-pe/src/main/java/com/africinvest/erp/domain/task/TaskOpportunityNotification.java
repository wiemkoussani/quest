package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Getter
@Setter
public class TaskOpportunityNotification {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;
  @Column(columnDefinition = "TEXT")
  private String description;

  @Column
  private Date date;

  @Column
  private Boolean seen = false;

  @Column
  private Boolean opened = false;

  @Column
  private String title;

  @Column
  private NotificationStatusEnum status;

  @ManyToOne
  private CompanyPortalUser user;

  public TaskOpportunityNotification() {
  }

  public TaskOpportunityNotification(String title, NotificationStatusEnum status, CompanyPortalUser user) {
    this.title = title;
    this.status = status;
    this.user = user;
    this.date = new Date();
  }

  public TaskOpportunityNotification(String title, NotificationStatusEnum type, CompanyPortalUser user, String description, Date date) {
    this.title = title;
    this.status = type;
    this.user = user;
    this.description = description;
    this.date = date;
  }
}
