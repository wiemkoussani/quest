package com.africinvest.erp.domain.deal;

import java.time.LocalDate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class HeldHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Double held;

  @Column
  private LocalDate heldDate;

  @ManyToOne
  private Deal deal;

  public HeldHistory(Double held, LocalDate heldDate, Deal deal) {
    this.held = held;
    this.heldDate = heldDate;
    this.deal = deal;
  }
}
