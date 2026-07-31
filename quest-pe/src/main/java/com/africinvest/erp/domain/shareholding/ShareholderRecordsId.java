package com.africinvest.erp.domain.shareholding;

import java.io.Serializable;
import java.util.Objects;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class ShareholderRecordsId implements Serializable {

  @Column(name = "shareholder_id")
  private Long shareholderId;

  @Column(name = "shareholdingEvent_id")
  private Long shareholdingEventId;

  public ShareholderRecordsId() {
  }

  public ShareholderRecordsId(Long shareholderId, Long shareholdingEventId) {
    this.shareholderId = shareholderId;
    this.shareholdingEventId = shareholdingEventId;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof ShareholderRecordsId)) {
      return false;
    }
    ShareholderRecordsId that = (ShareholderRecordsId) o;
    return Objects.equals(shareholderId, that.shareholderId)
        && Objects.equals(shareholdingEventId, that.shareholdingEventId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(shareholderId, shareholdingEventId);
  }
}
