package com.africinvest.erp.repository.positionFieldsConfig;

import com.africinvest.erp.domain.positionFieldsConfig.PositionFieldsTransactionConfig;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PositionFieldsTransactionConfigRepository extends JpaRepository<PositionFieldsTransactionConfig, Long>,
    RevisionRepository<PositionFieldsTransactionConfig, Long, Integer> {

  @Query("SELECT p FROM PositionFieldsTransactionConfig p " + "WHERE p.transactionNature.instrumentType = :instrumentType")
  List<PositionFieldsTransactionConfig> findByTransactionNatureInstrumentType(@Param("instrumentType") InstrumentTypeEnum instrumentType);

  @Query("SELECT p FROM PositionFieldsTransactionConfig p " + "WHERE p.transactionNature.code = :code")
  List<PositionFieldsTransactionConfig> findByTransactionNatureCode(@Param("code") String code);

  List<PositionFieldsTransactionConfig> findByTransactionNature_Id(Long transactionNatureId);

}
