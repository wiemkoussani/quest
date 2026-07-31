package com.africinvest.erp.domain.document;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@Audited
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "document_source", uniqueConstraints = {@UniqueConstraint(columnNames = {"moduleName", "sectionName"})})
public class DocumentSource {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String moduleName;

  @Column(nullable = false)
  private String sectionName;

  @OneToMany(mappedBy = "documentSource")
  private List<Document> documents = new ArrayList<>();


  public DocumentSource(String moduleName, String sectionName) {
    this.moduleName = moduleName;
    this.sectionName = sectionName;
  }
}