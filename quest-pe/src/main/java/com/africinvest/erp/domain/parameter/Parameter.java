package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.envers.Audited;

@Entity
@BatchSize(size = 20)
@Audited
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Getter
@Setter
public class Parameter {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Id
  @GeneratedValue(
      generator = "ParameterSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "ParameterSequence",
      allocationSize = 2
  )
  private Long id;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ParameterTypeEnum type;

  @Column
  private String value;

  @Column
  private Integer sortRank;

  @Column(name = "defaultValue", columnDefinition = "boolean default false")
  private boolean defaultValue = false;

  public static List<String> getParametersAsString(List<Parameter> parameters) {
    List<String> parameterList = new ArrayList<String>();
    for (Parameter param : parameters) {
      parameterList.add(param.getValue());
    }
    return parameterList;
  }

  @Deprecated
  public ParameterDto toParameterDto() {
    ParameterDto result = new ParameterDto(id, type, value, active, sortRank, defaultValue);
    return result;
  }
}
