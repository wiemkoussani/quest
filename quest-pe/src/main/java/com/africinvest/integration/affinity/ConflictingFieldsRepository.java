package com.africinvest.integration.affinity;

import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConflictingFieldsRepository extends CrudRepository<ConflictingFields, Long> {

  ConflictingFields findByTargetEntityIdAndFieldName(Long id, String fieldName);


  @Modifying
  @Query("update ConflictingFields c set c.crunchBaseValue=?3 where c.targetEntityId= ?1 and c.fieldName=?2")
  void updateCrunchBaseValue(Long targetEntityId, String fieldName, String value);


  @Modifying
  @Query("update ConflictingFields c set c.pitchbookValue=?3 where c.targetEntityId= ?1 and c.fieldName=?2")
  void updatePitchbookValue(Long targetEntityId, String fieldName, String value);

  @Query("Select c from  ConflictingFields c  where c.targetEntityId= ?1 and c.fieldName=?2 and (c.pitchbookValue=?3 or c.crunchBaseValue=?3 )")
  List<ConflictingFields> findByFieldNameAndValue(Long targetEntityId, String fieldName,
      String value);


}
