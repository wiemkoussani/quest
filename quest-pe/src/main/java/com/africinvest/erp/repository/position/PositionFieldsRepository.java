package com.africinvest.erp.repository.position;

import com.africinvest.erp.domain.position.PositionFields;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PositionFieldsRepository extends JpaRepository<PositionFields, Long> {

  PositionFields findByLabelAndLabelKey(String label, String labelKey);
  List<PositionFields> findByActiveTrueOrderBySortRankAsc();

    @Modifying
    @Query("update PositionFields p set p.active=false where p.id in ?1")
    void deletePositionFields(List<Long> ids);

    Optional<PositionFields> findByLabel(String positionFieldLabel);
}
