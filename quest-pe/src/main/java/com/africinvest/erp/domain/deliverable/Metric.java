package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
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
public class Metric {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Column
  private Date creationDate;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String identifier;

  @ManyToOne
  private Parameter level;

  @Column
  private String name;

  @ManyToOne
  private Parameter quantityType;

  @Enumerated(EnumType.STRING)
  private MetricReportingFormatEnum reportingFormat;

  @ManyToOne
  private MetricSection subSection;

  //  @ElementCollection
//  @JoinTable(name = "metric_id_associated_template", joinColumns = @JoinColumn(name = "metric_id"))
//  @OrderColumn
  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  private List<MetricDefinition> definitions;

  public Metric() {
    this.creationDate = new Date();
    this.definitions = new ArrayList<MetricDefinition>();
  }
}
