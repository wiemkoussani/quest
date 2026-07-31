package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.document.Document;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ProcessArtifactInstanceVersion {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @OneToMany
  private List<Document> documentList;

  @ManyToOne(fetch = FetchType.LAZY)
  private TeamMemberInstance uploader;


  @Column
  private Date uploadDate;

  @Column
  private String comment;

  @Column
  private String reasonOfRejection;

  public ProcessArtifactInstanceVersion() {
    this.documentList = new ArrayList<>();
  }
}
