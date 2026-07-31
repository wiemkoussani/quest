package com.africinvest.erp.domain.thirdParty;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "external_calendar")
public class ExternalCalendar {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "TEXT")
  private String name;

  @Column(columnDefinition = "TEXT")
  private String apiId;

  @Column(columnDefinition = "TEXT")
  private String provider;

  @Column(columnDefinition = "TEXT")
  private String specificCalendarName;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column(nullable = false, columnDefinition = "boolean default false")
  private boolean isDefault;

  @ManyToOne
  @JoinColumn(name = "third_party_configuration_id", nullable = false)
  private ThirdPartyConfiguration thirdPartyConfiguration;

}
