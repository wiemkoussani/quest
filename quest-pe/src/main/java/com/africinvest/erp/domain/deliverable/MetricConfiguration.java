package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class MetricConfiguration {

  public static final int NB_OF_COLUMNS = 10;
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ElementCollection
  private List<String> identifiers;

  @ManyToMany(targetEntity = Template.class)
  @JoinTable(name = "METRIC_CONFIGURATION_TEMPLATES", joinColumns = @JoinColumn(name = "CONFIGURATION_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "TEMPLATE_ID", referencedColumnName = "id"))
  private List<Template> templates;

  @Column
  private Integer nbOfColumns;

  @Column(nullable = false)
  private boolean sort;

  @Column(nullable = false)
  private boolean adaptable;

  @ManyToOne(targetEntity = Parameter.class)
  private Parameter categoryParam;

  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  public MetricConfiguration() {
    this.identifiers = new ArrayList<String>();
    this.templates = new ArrayList<Template>();
    this.setAdaptable(true);
    this.setNbOfColumns(NB_OF_COLUMNS);
    this.setSort(true);
  }

}
