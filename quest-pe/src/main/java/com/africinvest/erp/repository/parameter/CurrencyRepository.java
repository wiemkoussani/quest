package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.Currency;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CurrencyRepository extends CrudRepository<Currency, Long>,
    RevisionRepository<Currency, Long, Integer> {

  @Modifying
  @Query("update Currency p set p.active=false where p.id in ?1")
  public void deleteCurrencies(List<Long> ids);

  @Modifying
  @Query("update Currency p set p.defaultCurrency=false where p.id != ?1")
  public void updateDefaultCurrency(Long id);

  @Modifying
  @Query("update Currency p set p.reference=false where p.id != ?1")
  public void updateReferenceCurrency(Long id);

  // public List<Currency> findByActiveTrue();

  public List<Currency> findByActiveTrueOrderBySortRankAsc();

  public Currency findByReferenceTrueAndActiveTrue();

  public Currency findByDefaultCurrencyTrueAndActiveTrue();

  public List<Currency> findByNameAndActiveTrue(String currencyCode);

  @Query("select cur.name from Currency as cur where cur.active = true")
  public List<String> findActiveCurrencyNames();
}
