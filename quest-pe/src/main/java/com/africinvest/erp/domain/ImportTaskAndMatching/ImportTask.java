package com.africinvest.erp.domain.ImportTaskAndMatching;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Date;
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
public class ImportTask {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "file_id")
  private Document file;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "template_id")
  private Document template;

  private ImportTypeEnum type;

  @ElementCollection
  private List<String> selectedSheets;

  @ElementCollection
  private List<String> selectedFileColumns;

  @ElementCollection
  private List<String> selectedTemplateColumns;

  @ElementCollection
  private List<EnabledEntity> enabledEntities;

  private Long relatedId;

  private String relatedData;

  @JsonIgnore
  @ManyToOne
  private AIUser user;

  private Date creationDate;

}
