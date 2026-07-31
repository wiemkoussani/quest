package com.africinvest.erp.domain.parameter;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class MeetingCategory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String label;

  @Column(name = "active", columnDefinition = "boolean default true")
  private Boolean active;

  @Column
  private Integer sortRank;

  @Column(name = "identified", columnDefinition = "boolean default false")
  private boolean identified;

  @Column(name = "inPortfolio", columnDefinition = "boolean default false")
  private boolean inPortfolio;

  @Column(name = "exited", columnDefinition = "boolean default false")
  private boolean exited;

  @Column(name = "dead", columnDefinition = "boolean default false")
  private boolean dead;

  @ManyToMany(targetEntity = Parameter.class)
  @JoinTable(name = "MEETING_CATEGORY_PARAM", joinColumns = @JoinColumn(name = "MEETING_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "Param_ID", referencedColumnName = "id"))
  private List<Parameter> meetingTypes;

  public MeetingCategory() {
    this.meetingTypes = new ArrayList<Parameter>();
  }
}
