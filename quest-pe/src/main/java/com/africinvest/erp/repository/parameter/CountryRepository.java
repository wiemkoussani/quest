package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.Country;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CountryRepository extends CrudRepository<Country, Long>,
    RevisionRepository<Country, Long, Integer> {

  public List<Country> findAllByOrderBySortRank();

  @Modifying
  @Query("update Country p set p.active=false where p.id in ?1")
  public void deleteCountries(List<Long> ids);

  public List<Country> findByName(String name);

  @Query("select distinct country from Country as country where country.name LIKE %?1% and country.active=true")
  public List<Country> findByWordSearch(String word);

  @Query("select distinct country.name from Country as country where country.active=true")
  public List<String> findAllNames();

  @Query("select distinct country from Country as country where  country.active=true order by country.sortRank asc ")
  public List<Country> findAllActive();

  @Query("select distinct country from Country as country where  country.active=true order by country.name asc ")
  public List<Country> findAllActiveSortedByName();
}
