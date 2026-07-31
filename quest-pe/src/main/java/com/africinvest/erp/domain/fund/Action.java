package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Audited
@Getter
@Setter
public class Action {

  @Column
  private Date actionDate;

  // TODO Delete this field ?
  @NotAudited
  @OneToMany(targetEntity = Comment.class, mappedBy = "action")
  private List<Comment> comments;

  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  @Column(columnDefinition = "TEXT")
  private String comment;

  @ManyToOne
  private FundRaising fundRaising;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "TEXT")
  private String note;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ACTION_OWNERS", joinColumns = @JoinColumn(name = "ACTION_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "OWNER_ID", referencedColumnName = "id"))
  private List<AIUser> owners;

  @Column
  private float progress;

  public Action() {
    this.comments = new ArrayList<Comment>();
    this.owners = new ArrayList<AIUser>();
  }
}
