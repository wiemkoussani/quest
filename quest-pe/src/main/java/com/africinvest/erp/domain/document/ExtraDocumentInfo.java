package com.africinvest.erp.domain.document;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.parameter.EdmCategory;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Getter
@Setter
public class ExtraDocumentInfo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToMany(targetEntity = Document.class)
  private List<Document> documents;

  @ManyToOne
  private EdmCategory category;

  @ManyToOne
  private AfricinvestEntity africinvestEntity;

  @Column
  private Integer year;

  public ExtraDocumentInfo() {
    super();
  }

  public ExtraDocumentInfo(EdmCategory edmCategory, AfricinvestEntity africinvestEntity,
                           Integer date) {
    super();
    this.category = edmCategory;
    this.africinvestEntity = africinvestEntity;
    this.year = date;
  }
}
