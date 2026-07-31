package com.africinvest.erp.domain.workflow;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class StatusGroup {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @Column
  private Date creationDate;

  @ManyToMany(cascade = CascadeType.REMOVE)
  @JoinTable(name = "StatusGroup_Status", joinColumns = @JoinColumn(name = "STATUS_GROUP_ID"), inverseJoinColumns = @JoinColumn(name = "STATUS_ID"))
  private List<Status> status;

  public StatusGroup() {
    this.status = new ArrayList<Status>();
    this.creationDate = new Date();
  }

  public void addStatus(Status s) {
    this.status.add(s);
  }

  public Status getFirst() {
    for (Status status : status) {
      if (status.getRank() == 1) {
        return status;
      }
    }
    return null;
  }
}
