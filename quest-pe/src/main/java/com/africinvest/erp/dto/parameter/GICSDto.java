package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.commons.GICS;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GICSDto {

  private Long id;

  private String name;

  private GICSDto parent;

  public GICSDto rootParent() {
    GICSDto parent = this;
    while (parent.getParent() != null) {
      parent = parent.getParent();
    }
    return parent;
  }

  public Deque<GICSDto> ancestorsDeque() {
    Deque<GICSDto> sectorsDeque = new ArrayDeque<GICSDto>();
    GICSDto element = this;
    while (element != null) {
      sectorsDeque.addFirst(element);
      element = element.getParent();
    }
    return sectorsDeque;
  }

  @Deprecated
  public GICS toGICS() {
    GICS sector = new GICS();
    if (this.id != null) {
      sector.setId(this.id);
    }
    return sector;
  }

  @Override
  public boolean equals(Object obj) {
    boolean equal = false;
    if (obj != null && obj.getClass().equals(this.getClass()) && this.id.equals(
        ((GICSDto) obj).getId())) {
      equal = true;
    }
    return equal;
  }

  @Override
  public int hashCode() {
    int hash = this.id.intValue() + UUID.randomUUID().toString().length();
    return hash;
  }
}
