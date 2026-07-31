package com.africinvest.erp.domain.ImportTaskAndMatching;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@Builder
public class ImportMatching {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;

  private ImportTypeEnum type;

  @ElementCollection
  private List<String> selectedSheets;

  @ElementCollection
  @OrderColumn
  private List<String> selectedFileColumns;

  @ElementCollection
  @OrderColumn
  private List<String> selectedTemplateColumns;

  @ElementCollection
  private List<String> allFileSheetsAndColumns;

  @JsonIgnore
  @ManyToOne
  private AIUser user;
}
