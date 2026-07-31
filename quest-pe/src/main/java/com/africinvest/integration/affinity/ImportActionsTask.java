package com.africinvest.integration.affinity;

import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.GenericGenerator;

@Entity
public class ImportActionsTask {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date date;

  @Column
  private Long lastReceivedId;

  public ImportActionsTask(Date date, Long lastReceivedId) {
    this.date = date;
    this.lastReceivedId = lastReceivedId;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Date getDate() {
    return date;
  }

  public void setDate(Date date) {
    this.date = date;
  }

  public Long getLastReceivedId() {
    return lastReceivedId;
  }

  public void setLastReceivedId(Long lastReceivedId) {
    this.lastReceivedId = lastReceivedId;
  }

}
