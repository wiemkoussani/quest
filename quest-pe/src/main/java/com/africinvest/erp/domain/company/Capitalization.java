package com.africinvest.erp.domain.company;

import com.africinvest.erp.domain.document.Document;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Capitalization {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY)
  private Company company;

  @OneToMany(mappedBy = "capitalization")
  private List<CapTable> capTables;

  @OneToMany
  private List<Document> documents;

  public Capitalization() {
    this.documents = new ArrayList<Document>();
    this.capTables = new ArrayList<CapTable>();
  }

  public void addCapTable(CapTable capTable) {
    this.getCapTables().add(capTable);
    capTable.setCapitalization(this);
  }
}
