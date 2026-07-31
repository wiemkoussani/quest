package com.africinvest.erp.domain.mission;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.CascadeType;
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

@Audited
@Entity
@Getter
@Setter
public class Mission {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String label;

  @Column
  private Date startDate;

  @Column
  private Date endDate;

  @ManyToOne(targetEntity = Location.class)
  private Location departure;

  @ManyToOne(targetEntity = Location.class)
  private Location destination;

  @ManyToMany(targetEntity = Location.class)
  @JoinTable(name = "PLACES_TO_VISIT", joinColumns = @JoinColumn(name = "MISSION_REQUEST_ID",
      referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "LOCATION_ID",
      referencedColumnName = "id"))
  private List<Location> placesToVisit;

  @Column
  private String description;
  @Column
  private String objective;
  @Column
  private String feedback;
  @OneToMany(targetEntity = TransportReservation.class, cascade = {CascadeType.PERSIST,
      CascadeType.REMOVE})
  private List<TransportReservation> transportReservations;

  @OneToMany(targetEntity = OtherReservation.class, cascade = {CascadeType.PERSIST,
      CascadeType.REMOVE})
  private List<OtherReservation> otherReservations;

  @OneToMany(targetEntity = Document.class, cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
  private List<Document> justifications = new ArrayList<Document>();
  ;

  @OneToMany(targetEntity = Budget.class, cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
  private List<Budget> budget;
  @OneToMany(targetEntity = RealTransportReservation.class, cascade = {CascadeType.PERSIST,
      CascadeType.REMOVE})
  private List<RealTransportReservation> realTransportReservation;

  @OneToMany(targetEntity = RealOtherReservation.class, cascade = {CascadeType.PERSIST,
      CascadeType.REMOVE})
  private List<RealOtherReservation> realOtherReservation;
  @OneToMany(targetEntity = Document.class, mappedBy = "missionDoc")
  private List<Document> documents = new ArrayList<Document>();
  @OneToMany(targetEntity = Expense.class, cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
  private List<Expense> expenses;
  @OneToMany(targetEntity = MissionAdvance.class, cascade = {CascadeType.PERSIST,
      CascadeType.REMOVE})
  private List<MissionAdvance> missionAdvances;
  @OneToMany(targetEntity = Activity.class, mappedBy = "mission", fetch = FetchType.LAZY, cascade = {
      CascadeType.PERSIST, CascadeType.REMOVE})
  private List<Activity> activities;
  @ManyToOne
  private AIUser validator;

  public Mission() {
    activities = new ArrayList<Activity>();
  }
}
