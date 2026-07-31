package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.mission.MissionRequest;
import com.africinvest.erp.domain.mission.OtherReservation;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class OtherReservationSpecification implements FilterSpecification<OtherReservation> {

  List<Long> missionRequestId;


  @Override
  public Predicate toFilterPredicate(Root<OtherReservation> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    if (!missionRequestId.isEmpty()) {

      Subquery<Long> missionRequestSubquery = query.subquery(Long.class);
      Root<MissionRequest> missionRequestRoot = missionRequestSubquery.from(MissionRequest.class);
      missionRequestSubquery.select(missionRequestRoot.join("otherReservations").get("id"))
          .where(missionRequestRoot.get("id").in(missionRequestId));
      Predicate otherReservationPredicate = root.get("id").in(missionRequestSubquery);
      predicateList.add(otherReservationPredicate);
    }
    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
