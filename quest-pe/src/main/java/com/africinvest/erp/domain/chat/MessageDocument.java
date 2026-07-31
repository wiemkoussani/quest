package com.africinvest.erp.domain.chat;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.enumerations.FileTypeEnum;
import jakarta.persistence.*;
import lombok.Data;

@Embeddable
@Data
public class MessageDocument {

  @ManyToOne
  Document document;
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private FileTypeEnum fileType;


}
