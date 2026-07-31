package com.africinvest.erp.domain.task;


import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.UpdateTaskTypeEnum;
import java.util.Date;
import java.util.Set;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Entity
@Getter
@Setter
public class UpdateTask extends Task implements ArchivableByUsers {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @OneToOne
  private Document relatedDocument;


  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "UpdateDocument_ArchivedByUsers", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private Set<AIUser> archivedByUsers;

  @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
  @JoinTable(name = "UPDATE_DOCUMENT_TASK_VALIDATOR", joinColumns = @JoinColumn(name = "REQUEST_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AIUSER_ID", referencedColumnName = "id"))
  private Set<AIUser> concernedUsers;

  @Column
  private Date validationDate;

  @Column
  private Boolean validated;

  @Column
  private String relatedTo;

  @Column
  private UpdateTaskTypeEnum relatedToType;


  public UpdateTask() {
    this.setSpecificType(SpecificTaskTypeEnum.UPDATE_DOCUMENT);
  }
}
