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
public class TransitionSnapshot {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date creationDate;


  @OneToMany(mappedBy = "transitionSnapshot", cascade = CascadeType.REMOVE)
  private List<TransitionItem> transitionItemList;

  @ManyToOne(cascade = CascadeType.REMOVE)
  @JoinColumn(name = "STATUS_GROUP_ID")
  private StatusGroup statusGroup;

  public TransitionSnapshot() {
    this.transitionItemList = new ArrayList<>();
  }

  public void addTransitionItem(TransitionItem transitionItem) {
    this.transitionItemList.add(transitionItem);
  }
}
