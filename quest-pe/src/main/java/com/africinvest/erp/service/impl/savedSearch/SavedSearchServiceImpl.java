package com.africinvest.erp.service.impl.savedSearch;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.savedSearch.SavedSearchMapper;
import com.africinvest.erp.domain.savedSearch.SavedSearch;
import com.africinvest.erp.dto.savedSearch.SavedSearchDto;
import com.africinvest.erp.dto.savedSearch.SavedSearchViewDto;
import com.africinvest.erp.enumerations.SavedSearchTypeEnum;
import com.africinvest.erp.repository.savedSearch.SavedSearchRepository;
import com.africinvest.erp.service.savedSearch.ISavedSearchService;
import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class SavedSearchServiceImpl implements ISavedSearchService {

  private final SavedSearchRepository savedSearchRepository;
  private final SavedSearchMapper savedSearchMapper;
  private final SessionBean session;

  @Override
  public Long saveSearchForClient(SavedSearchViewDto savedSearchViewDto) {
    SavedSearchTypeEnum savedSearchTypeEnum =
        SavedSearchTypeEnum.valueOf(savedSearchViewDto.getSavedSearchClient());
    SavedSearch savedSearch =
        savedSearchRepository.findBySavedSearchNameAndSavedSearchTypeEnum(
            savedSearchViewDto.getSavedSearchName(), savedSearchTypeEnum);
    if (savedSearch != null) {
      savedSearch.setSavedSearchContent(savedSearchViewDto.getSearchToSave());
      return this.savedSearchRepository.save(savedSearch).getId();
    }
    return this.savedSearchRepository
        .save(
            new SavedSearch(
                savedSearchViewDto.getSearchToSave(),
                savedSearchViewDto.getSavedSearchName(),
                savedSearchViewDto.getDescription(),
                savedSearchTypeEnum,
                this.session.getUser()))
        .getId();
  }

  @Override
  public List<SavedSearchDto> getAllSavedSearchOfSpecificType(String savedSearchClient) {

    List<SavedSearchDto> savedSearchDtos;
    try {
      savedSearchDtos =
          this.savedSearchRepository
              .findBySavedSearchTypeEnumAndOfUser(
                  SavedSearchTypeEnum.valueOf(savedSearchClient), this.session.getUser())
              .stream()
              .map(this.savedSearchMapper::savedSearchToSavedSearchDto)
              .toList();
      return savedSearchDtos;
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  @Override
  public void deleteSavedSearchById(Long savedSearchId) {
    this.savedSearchRepository.deleteById(savedSearchId);
  }

  @Override
  public void updateSavedSearchWithId(Long savedSearchId, SavedSearchViewDto savedSearchViewDto) {
    Optional<SavedSearch> savedSearchOptional = this.savedSearchRepository.findById(savedSearchId);
    if (savedSearchOptional.isPresent()) {
      SavedSearch savedSearch = savedSearchOptional.get();
      savedSearch.setSavedSearchName(savedSearchViewDto.getSavedSearchName());
      savedSearch.setDescription(savedSearchViewDto.getDescription());
      this.savedSearchRepository.save(savedSearch);
    }
  }
}
