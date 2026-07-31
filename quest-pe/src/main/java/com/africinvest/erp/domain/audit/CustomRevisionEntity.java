package com.africinvest.erp.domain.audit;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.listeners.CustomRevisionEntityListener;
import java.io.Serial;
import java.io.Serializable;
import java.text.DateFormat;
import java.util.Date;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.hibernate.envers.RevisionEntity;
import org.hibernate.envers.RevisionNumber;
import org.hibernate.envers.RevisionTimestamp;

@Entity
@Table(name = "REVINFO")
@RevisionEntity(CustomRevisionEntityListener.class)
public class CustomRevisionEntity implements Serializable {

  @Serial
  private static final long serialVersionUID = 8530213963961662300L;


  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @RevisionNumber
  private int id;

  @RevisionTimestamp
  private long timestamp;

  @ManyToOne
  private AIUser user;

  public CustomRevisionEntity() {
  }

  public int getId() {
    return this.id;
  }

  public void setId(int id) {
    this.id = id;
  }

  @Transient
  public Date getRevisionDate() {
    return new Date(this.timestamp);
  }

  public long getTimestamp() {
    return this.timestamp;
  }

  public void setTimestamp(long timestamp) {
    this.timestamp = timestamp;
  }

  public boolean equals(Object o) {
    if (this == o) {
      return true;
    } else if (!(o instanceof CustomRevisionEntity)) {
      return false;
    } else {
      CustomRevisionEntity that = (CustomRevisionEntity) o;
      return this.id == that.id && this.timestamp == that.timestamp;
    }
  }

  public int hashCode() {
    int result = this.id;
    result = 31 * result + (int) (this.timestamp ^ this.timestamp >>> 32);
    return result;
  }

  public String toString() {
    return "DefaultRevisionEntity(id = " + this.id + ", revisionDate = "
        + DateFormat.getDateTimeInstance().format(this.getRevisionDate()) + ")";
  }

  public AIUser getUser() {
    return user;
  }

  public void setUser(AIUser user) {
    this.user = user;
  }
}
