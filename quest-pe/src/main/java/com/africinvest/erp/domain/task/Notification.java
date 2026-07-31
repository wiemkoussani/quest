package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.forum.Comment;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.enumerations.NotificationTypeEnum;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Notification {

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column
  private Date date;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @Column
  private boolean opened;

  @Column
  private String title;

  @Column
  private NotificationStatusEnum status;

  @ManyToOne
  private AIUser user;
  @OneToOne
  private Comment comment;
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private NotificationTypeEnum type;

  /*
   * @ManyToOne private AffinityTask targetTask;
   */

  @Column
  private Long relatedEntityId;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen;

  public Notification() {
  }

  public Notification(String title, NotificationStatusEnum status, AIUser user) {
    this.title = title;
    this.status = status;
    this.user = user;
    this.date = new Date();
  }

  public Notification(String title, NotificationStatusEnum type, AIUser user, String description) {
    this.title = title;
    this.status = type;
    this.user = user;
    this.description = description;
    this.date = new Date();
  }
}
