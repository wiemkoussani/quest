package com.africinvest.erp.service.impl.searchHistory;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.DealOverviewMapper;
import com.africinvest.erp.converters.mappers.SearchHistoryMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SearchHistory;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.searchHistory.SearchHistoryRepository;
import com.africinvest.erp.service.searchHistory.ISavedHistory;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SavedHistoryServiceImpl implements ISavedHistory {

  public static final int HistorySearchMaxNumber = 5;
  private final SearchHistoryRepository searchHistoryRepository;
  private final DealRepository dealRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final SessionBean sessionBean;
  private final DealOverviewMapper dealOverviewMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final SearchHistoryMapper searchHistoryMapper;

  @Transactional
  @Override
  public void saveSearchForEntity(Long entityId, String type) {
    List<SearchHistory> searchHistoryList =
        new ArrayList<>(this.searchHistoryRepository.findByUser_Id(sessionBean.getUserId()));
    Deal deal = null;
    SearchHistory searchHistory;
    AfricinvestEntitySummary entitySummary = null;
    Optional<Deal> dealToSave = this.dealRepository.findById(entityId);
    Optional<AfricinvestEntitySummary> africinvestEntityToSave =
        this.africinvestEntitySummaryRepository.findById(entityId);
    if (type.equals("DEAL")) {
      deal = constructDeal(type, dealToSave, deal);
    } else {
      entitySummary = constructEntitySummary(africinvestEntityToSave, entitySummary);
    }
    searchHistory = constructSearchHistory(entitySummary, deal);
    saveHistory(searchHistoryList, searchHistory);
  }

  @Transactional
  public AfricinvestEntitySummary constructEntitySummary(
      Optional<AfricinvestEntitySummary> africinvestEntityToSave,
      AfricinvestEntitySummary entitySummary) {
    if (africinvestEntityToSave.isPresent()) {
      entitySummary = africinvestEntityToSave.get();
    }
    return entitySummary;
  }

  @Transactional
  public Deal constructDeal(String type, Optional<Deal> dealToSave, Deal deal) {
    if (type.equals("DEAL") && dealToSave.isPresent()) {
      deal = dealToSave.get();
    }
    return deal;
  }

  @Transactional
  public void saveHistory(List<SearchHistory> searchHistoryList, SearchHistory searchHistory) {
    SearchHistory savedHistory = getSavedHistory(searchHistoryList, searchHistory);
    if (searchHistoryList.size() <= HistorySearchMaxNumber) {
      if (savedHistory != null) {
        this.searchHistoryRepository.deleteById(savedHistory.getId());
      }
      this.searchHistoryRepository.save(searchHistory);
    } else {
      if (savedHistory != null) {
        this.searchHistoryRepository.deleteById(savedHistory.getId());
      } else {
        this.searchHistoryRepository.deleteById(searchHistoryList.get(0).getId());
      }
      this.searchHistoryRepository.save(searchHistory);
    }
  }

  public SearchHistory getSavedHistory(
      List<SearchHistory> searchHistoryList, SearchHistory searchHistory) {
    if (searchHistory.getDeal() != null) {
      Optional<SearchHistory> savedSearchHistory = searchHistoryList.stream()
          .filter(search -> search.getDeal() != null)
          .filter(
              currentSearch ->
                  currentSearch.getDeal().getId().equals(searchHistory.getDeal().getId()))
          .findFirst();
      if (savedSearchHistory.isPresent()) {
        return savedSearchHistory.get();
      }
    }
    if (searchHistory.getEntitySummary() != null) {

      Optional<SearchHistory> savedSearchHistory = searchHistoryList.stream()
          .filter(search -> search.getEntitySummary() != null)
          .filter(
              currentSearch ->
                  currentSearch
                      .getEntitySummary()
                      .getId()
                      .equals(searchHistory.getEntitySummary().getId()))
          .findFirst();
      if (savedSearchHistory.isPresent()) {
        return savedSearchHistory.get();
      }
    }
    return null;
  }

  @Transactional
  public SearchHistory constructSearchHistory(AfricinvestEntitySummary entitySummary, Deal deal) {
    SearchHistory searchHistory;
    if (entitySummary != null) {
      searchHistory = new SearchHistory("", entitySummary, null, sessionBean.getUser());
    } else {
      searchHistory = new SearchHistory("", null, deal, sessionBean.getUser());
    }
    return searchHistory;
  }

  @Override
  public List<Object> getAllSearchHistory() {
    List<DealNameDto> result = new ArrayList<>();
    List<AfricinvestEntityDto> resultList = new ArrayList<>();
    List<Object> megedList = new ArrayList<>();
    List<SearchHistory> savedHistoryList =
        this.searchHistoryRepository.findByUser_Id(sessionBean.getUserId());
    List<Object> searchHistoryWithDeals =
        savedHistoryList.stream()
            .filter(element -> element.getDeal() != null)
            .map(searchHistoryMapper::searchHistoryToSearchHistoryDto)
            .map(Object.class::cast)
            .toList();

    List<Object> searchHistoryWithSummary =
        savedHistoryList.stream()
            .filter(element -> element.getEntitySummary() != null)
            .map(searchHistoryMapper::searchHistoryToSearchHistoryDto)
            .map(Object.class::cast)
            .toList();
    megedList.addAll(searchHistoryWithDeals);
    megedList.addAll(searchHistoryWithSummary);

    return megedList;
  }
}
