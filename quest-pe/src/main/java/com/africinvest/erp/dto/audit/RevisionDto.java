package com.africinvest.erp.dto.audit;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.history.RevisionMetadata;

@Getter
@Setter
public class RevisionDto<S, T> {

  private T entity;

  private CustomRevisionEntityDto revisionEntity;

  private RevisionMetadata.RevisionType revisionType;
}
