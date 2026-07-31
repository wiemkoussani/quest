package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.mission.MissionRequest;
import com.africinvest.erp.domain.mission.TransportReservation;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class TransportReservationSpecification implements FilterSpecification<TransportReservation> {

  List<Long> missionRequestId;

  @Override
  public Predicate toFilterPredicate(Root<TransportReservation> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    if (!missionRequestId.isEmpty()) {

      Subquery<Long> missionRequestSubquery = query.subquery(Long.class);
      Root<MissionRequest> missionRequestRoot = missionRequestSubquery.from(MissionRequest.class);
      missionRequestSubquery.select(missionRequestRoot.join("transportReservations").get("id"))
          .where(missionRequestRoot.get("id").in(missionRequestId));
      Predicate transportReservationPredicate = root.get("id").in(missionRequestSubquery);
      predicateList.add(transportReservationPredicate);
    }
    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
