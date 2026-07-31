package com.africinvest.erp.domain.mission;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.task.MissionTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.MissionRequestStatusEnum;
import java.util.Date;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Audited
@Entity
@Getter
@Setter
public class MissionRequest {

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

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "PLACES_TO_VISIT",
      joinColumns = @JoinColumn(name = "MISSION_REQUEST_ID", referencedColumnName = "id"),
      inverseJoinColumns = @JoinColumn(name = "LOCATION_ID", referencedColumnName = "id"),
      uniqueConstraints = @UniqueConstraint(columnNames = {"MISSION_REQUEST_ID", "LOCATION_ID"}))
  private List<Location> placesToVisit;

  @Column
  private String description;
  @Column
  private String objective;
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private MissionRequestStatusEnum missionRequestStatus;

  @OneToMany(targetEntity = TransportReservation.class, cascade = {CascadeType.PERSIST,
      CascadeType.REMOVE})
  private List<TransportReservation> transportReservations;

  @OneToMany(targetEntity = OtherReservation.class, cascade = {CascadeType.PERSIST,
      CascadeType.REMOVE})
  private List<OtherReservation> otherReservations;

  @OneToMany(targetEntity = Document.class, cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
  private List<Document> justifications;
  @OneToMany(targetEntity = Document.class, mappedBy = "request")
  private List<Document> documents;

  @OneToMany(targetEntity = Budget.class, cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
  private List<Budget> budget;
  @ManyToOne
  private AIUser validator;
  @OneToOne(mappedBy = "missionRequest", cascade = CascadeType.REMOVE)
  private MissionTask task;

  public MissionRequest(Long id, String label, Date startDate, Date endDate, Location departure,
      Location destination, List<Location> placesToVisit, String description,
      MissionRequestStatusEnum missionRequestStatus,
      List<TransportReservation> transportReservations,
      List<OtherReservation> otherReservations, List<Document> justifications,
      String objective) {
    this.id = id;
    this.label = label;
    this.startDate = startDate;
    this.endDate = endDate;
    this.departure = departure;
    this.destination = destination;
    this.placesToVisit = placesToVisit;
    this.description = description;
    this.missionRequestStatus = missionRequestStatus;
    this.transportReservations = transportReservations;
    this.otherReservations = otherReservations;
    this.justifications = justifications;
    this.objective = objective;
  }

  public MissionRequest() {
  }


}
