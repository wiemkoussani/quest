package com.africinvest.erp.domain.timeSheet;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class MonthlyTimeSheet {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  @Column
  String month;

  @Column
  int year;

  @ManyToOne
  AIUser collaborator;

  @ElementCollection
  List<WorkLoad> workLoadDistribution;

  public MonthlyTimeSheet() {
    this.workLoadDistribution = new ArrayList<>();
  }
}
