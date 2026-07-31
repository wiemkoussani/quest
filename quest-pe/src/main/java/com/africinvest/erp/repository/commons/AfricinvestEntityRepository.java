package com.africinvest.erp.repository.commons;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface AfricinvestEntityRepository extends CrudRepository<AfricinvestEntity, Long>,
        RevisionRepository<AfricinvestEntity, Long, Integer> {

    List<AfricinvestEntity> findAll();


    List<AfricinvestEntity> findAllByIdIn(List<Long> ids);
    
    @Modifying(clearAutomatically = true)
    @Query(value = "DELETE FROM africinvest_entity WHERE id = ?1", nativeQuery = true)
    void deleteByIdNative(Long id);
}
