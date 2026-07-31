package com.africinvest.erp.domain.complianceRule;

import com.africinvest.erp.enumerations.RuleOperatorEnum;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ComplianceRuleOperand implements Serializable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @ManyToOne
  private ComplianceEntityField field;
  @ManyToOne
  private ComplianceOperator operator;
  @Column
  @Enumerated(EnumType.STRING)
  private RuleOperatorEnum nextOperandOperation;
  @OneToOne(cascade = CascadeType.REMOVE)
  private ComplianceRule subRule;
  @Lob
  @Basic
  private byte[] valuesByteArray;
  @ManyToOne
  private ComplianceRule rule;
  private Integer sortRank;

  private String collectionOperator;

  public List<Object> getValues() {
    ByteArrayInputStream bos = new ByteArrayInputStream(valuesByteArray);
    ObjectInputStream objectInputStream = null;
    try {
      objectInputStream = new ObjectInputStream(bos);
      return (List<Object>) objectInputStream.readObject();
    } catch (IOException e) {
      throw new RuntimeException(e);
    } catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    }
  }
  public List<Object> getResolvedValues() {
    ByteArrayInputStream bos = new ByteArrayInputStream(valuesByteArray);
    ObjectInputStream objectInputStream = null;
    try {
      objectInputStream = new ObjectInputStream(bos);
      List<Object> result=(List<Object>) objectInputStream.readObject();
      result=result.stream() .map(this::resolveDynamicValue).toList();
      return result;
    } catch (IOException e) {
      throw new RuntimeException(e);
    } catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    }
  }
  private Object resolveDynamicValue(Object value) {
    if (value instanceof String s) {
      return switch (s.toLowerCase()) {
        case "today" -> new Date();
        default -> value;
      };
    }
    return value;
  }

  public void setValues(List<Object> objects) {
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    ObjectOutputStream oos = null;
    try {
      oos = new ObjectOutputStream(bos);
      oos.writeObject(objects);
      valuesByteArray = bos.toByteArray();

    } catch (IOException e) {
      throw new RuntimeException(e);
    }

  }

}
