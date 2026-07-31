package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.NotAudited;


@Entity
@Getter
@Setter
public class ConflictedOutlookContact {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String firstName;

  @Column
  private String lastName;

  @ManyToOne
  private AfricinvestEntity employee;

  @Column
  private String mainMail;

  @Column
  private String mainPhone;

  @Column
  private String jobTitle;

  @NotAudited
  @ManyToOne
  private Parameter job;

  @Column
  private String address;

  @Column
  private Date creationDate;

  @OneToOne
  private Contact identicalContact;

  public ConflictedOutlookContact() {
    super();
  }

  public ConflictedOutlookContact(String firstName, String lastName, AfricinvestEntity employee,
      String mainMail,
      String mainPhone, Parameter jobTitle, String address) {
    super();
    this.firstName = firstName;
    this.lastName = lastName;
    this.employee = employee;
    this.mainMail = mainMail;
    this.mainPhone = mainPhone;
    this.job = jobTitle;
    this.address = address;
  }

}
