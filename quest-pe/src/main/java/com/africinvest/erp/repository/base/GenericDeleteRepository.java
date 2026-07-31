package com.africinvest.erp.repository.base;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Shared bulk delete / dissociation operations for aggregate-root teardown.
 * Field paths use JPA navigation syntax: "deal", "company.id", "committee.deal.id".
 */
@NoRepositoryBean
public interface GenericDeleteRepository<T, ID extends Serializable>
    extends JpaRepository<T, ID>, JpaSpecificationExecutor<T> {

  // delete from T where {fieldPath} = value
  int deleteWhereEquals(String fieldPath, Object value);

  // delete from T where {fieldPath} in (values)
  int deleteWhereIn(String fieldPath, Collection<?> values);

  // update T set {fieldPath} = null where {fieldPath}.id = fkId
  int nullifyWhereFkEquals(String fieldPath, Object fkId);

  // update T set {fieldPath} = null where {fieldPath}.id in (fkIds)
  int nullifyWhereFkIn(String fieldPath, Collection<?> fkIds);

  // select {selectPath} from T where {fieldPath} = value
  <R> List<R> selectWhereEquals(String selectPath, Class<R> resultType,
                                String fieldPath, Object value);

  // select {selectPath} from T where {fieldPath} in (values)
  <R> List<R> selectWhereIn(String selectPath, Class<R> resultType,
                            String fieldPath, Collection<?> values);
}
