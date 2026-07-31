package com.africinvest.erp.repository.position;

import com.africinvest.erp.domain.position.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PositionRepository extends JpaRepository<Position, Long>, RevisionRepository<Position, Long, Integer> {

}
