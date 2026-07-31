package com.africinvest.erp.service.impl.DynamicLink;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.dynamicLink.DynamicLinkMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.general.StaticCategory;
import com.africinvest.erp.domain.relations.BidirectionalRelation;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.domain.relations.UserDynamicLink;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.dynmicLink.DynamicCategoryDto;
import com.africinvest.erp.dto.relations.*;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.general.IStaticCategoryRepository;
import com.africinvest.erp.repository.relations.BidirectionalRelationRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.repository.relations.UserDynamicLinkRepository;
import com.africinvest.erp.repository.specification.BidirectionalRelationSpecification;
import com.africinvest.erp.repository.specification.DynamicLinkSpecification;
import com.africinvest.erp.service.relations.IDynamicLinkService;
import jakarta.persistence.Tuple;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class DynamicLinkViewServiceImpl implements IDynamicLinkService {

    private final DynamicLinkMapper dynamicLinkMapper;
    private final DynamicLinkRepository dynamicLinkRepo;
    private final BidirectionalRelationRepository bidirectionalRelationRepository;
    private final ParameterMapper parameterMapper;
    private final IStaticCategoryRepository iStaticCategoryRepository;
    private final AfricinvestEntityMapper africinvestEntityMapper;
    private final UserDynamicLinkRepository userDynamicLinkRepository;

    @Override
    public ResponseEntity<ResultListWrapper<DynamicRelationDto>> getDynamicLinks(
            Long contactId,
            DynamicRelationDto filter,
            int page,
            int itemPerPage,
            String sortField,
            String order,
            String groupByField,
            String searchTerm) {
        return getGlobalDynamicLinks(contactId, contactId, filter, page, itemPerPage, sortField, order, groupByField, searchTerm);
    }

    @Override
    public ResponseEntity<ResultListWrapper<DynamicRelationDto>> getDynamicLinks(Long contactId, Long investorId,
                                                                                 DynamicRelationDto filter, int page,
                                                                                 int itemPerPage, String sortField, String order,
                                                                                 String groupByField, String searchTerm) {
        return getGlobalDynamicLinks(investorId, contactId, filter, page, itemPerPage, sortField, order, groupByField, searchTerm);
    }

    private ResponseEntity<ResultListWrapper<DynamicRelationDto>> getGlobalDynamicLinks(Long bidirectionalId, Long dynamicLinkId,
                                                                                        DynamicRelationDto filter, int page, int itemPerPage, String sortField, String order, String groupByField, String searchTerm) {
        PageRequest pageRequestDynamicLink = PageRequest.of(page - 1, itemPerPage);
        PageRequest pageRequestBidirectionalRelation = PageRequest.of(page - 1, itemPerPage);

        SpecificationConfig specificationConfig =
                new SpecificationConfig(sortField, order, groupByField, searchTerm);
        Specification<DynamicLink> dynamicLinkSpecification =
                Specification.where(
                        new EntitySpecification<>(
                                new DynamicLinkSpecification(dynamicLinkId, filter), specificationConfig));

        Specification<BidirectionalRelation> bidirectionalRelationSpecification =
                Specification.where(
                        new EntitySpecification<>(
                                new BidirectionalRelationSpecification(bidirectionalId, filter), specificationConfig));

        ResultListWrapper<DynamicRelationDto> resultListWrapper =
                calculatePaginationForDynamicLink(
                        itemPerPage,
                        bidirectionalId,
                        page,
                        bidirectionalRelationSpecification,
                        dynamicLinkSpecification,
                        pageRequestDynamicLink,
                        pageRequestBidirectionalRelation, dynamicLinkId);

        resultListWrapper.setResults(
                resultListWrapper.getResults().stream()
                        .filter(ele -> !(ele.getLinkType().equals(LinkTypeScopeEnum.INVESTOR.getLabelKey())))
                        .toList());

        List<DynamicRelationDto> filtered = resultListWrapper.getResults().stream()
                .filter(ele -> !ele.getLinkType().equals(LinkTypeScopeEnum.INVESTOR.getLabelKey()))
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                dto -> dto.getEntityName() + "|" + dto.getLinkType() + "|" + dto.getLinkSubType() + "|" + dto.getEntityType(),
                                dto -> dto,
                                (existing, duplicate) -> existing,
                                LinkedHashMap::new
                        ),
                        map -> new ArrayList<>(map.values())
                ));

        resultListWrapper.setResults(filtered);
        return new ResponseEntity<>(resultListWrapper, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<List<DynamicCategoryDto>> getAllCategories() {
        Map<String, DynamicCategoryDto> staticCategoriesMap = getStaticCategoriesMap();

        Map<String, DynamicCategoryDto> map = getDynamicCategoryDtoMap();
        List<DynamicCategoryDto> dynamicCategoryDtos = new ArrayList<>();
        Map<String, DynamicCategoryDto> mergedMap = new HashMap<>();
        mergedMap.putAll(map);
        for (String key : staticCategoriesMap.keySet()) {
            DynamicCategoryDto dynamicCategoryDto = mergedMap.get(key);
            if (dynamicCategoryDto != null) {
                dynamicCategoryDto.getSubCategory().addAll(staticCategoriesMap.get(key).getSubCategory());
            }
        }
        dynamicCategoryDtos.addAll(mergedMap.values());
        return dynamicCategoryDtos.isEmpty()
                ? new ResponseEntity<>(HttpStatus.NOT_FOUND)
                : new ResponseEntity<>(dynamicCategoryDtos, HttpStatus.OK);
    }

    @Override
    public void updateDynamicLink(DynamicLinkDto dynamicLinkDto) {
        Optional<DynamicLink> dynamicLinkToUpdate =
                this.dynamicLinkRepo.findById(dynamicLinkDto.getLinkId());
        if (dynamicLinkToUpdate.isPresent()) {
            DynamicLink dynamicLink = dynamicLinkToUpdate.get();
            dynamicLink.setDescription(dynamicLinkDto.getDescription());
            dynamicLinkRepo.save(dynamicLink);
        }
    }

    @Override
    public void updateUserDynamicLink(DynamicLinkDto dynamicLinkDto) {
        Optional<UserDynamicLink> dynamicLinkToUpdate =
                this.userDynamicLinkRepository.findById(dynamicLinkDto.getLinkId());
        if (dynamicLinkToUpdate.isPresent()) {
            UserDynamicLink dynamicLink = dynamicLinkToUpdate.get();
            dynamicLink.setDescription(dynamicLinkDto.getDescription());
            userDynamicLinkRepository.save(dynamicLink);
        }
    }

    @Override
    public List<DynamicRelationDto> findAllLinksBySummaryId(Long summaryId) {
        List<DynamicRelationDto> dynamicRelationDtoList = new ArrayList<>();
        List<DynamicLink> dynamicLinks = this.dynamicLinkRepo.findAllByEntitySummary_Id(summaryId);
        List<DynamicRelationDto> relationLinks =
                this.bidirectionalRelationRepository.findByRelationOwner_Id(summaryId).stream()
                        .map(parameterMapper::bidirectionalRelationToDynamicLinkDto)
                        .toList()
                        .stream()
                        .map(dynamicLinkMapper::dynamicLinkDtoToBidirectionalRelationDto)
                        .toList();

        dynamicLinks.forEach(
                dynamicLinkDto -> {
                    DynamicRelationDto dynamicRelationDto =
                            dynamicLinkMapper.dynamicLinkToDynamicRelationDto(dynamicLinkDto);
                    dynamicRelationDto.setBidirectional(true);
                    dynamicRelationDtoList.add(dynamicRelationDto);
                });
        dynamicRelationDtoList.addAll(relationLinks);
        return dynamicRelationDtoList;
    }

    @Override
    public EntityRelatedDto getEntityRelated(long dynamicLinkId, boolean isBidirectional) {
        if (isBidirectional) {
            Optional<BidirectionalRelation> bidirectionalRelationOptional = this.bidirectionalRelationRepository.findById(dynamicLinkId);
            if (isOppositeProvided(bidirectionalRelationOptional)) {
                AfricinvestEntitySummary relatedEntity = bidirectionalRelationOptional.get().getOpposite().getRelationOwner();
                return this.africinvestEntityMapper.africinvestEntitySummaryToEntityRelatedDto(relatedEntity);
            }
        } else {
            Optional<DynamicLink> dynamicLinkOptional = this.dynamicLinkRepo.findById(dynamicLinkId);
            if (dynamicLinkOptional.isPresent()) {
                return this.dynamicLinkMapper.dynamicLinkToEntityRelatedDto(dynamicLinkOptional.get());
            }
        }
        return null;
    }

    @Override
    public DynamicLinkParametersDto getDynamicLinkParameters() {
        DynamicLinkParametersDto dynamicLinkParametersDto = new DynamicLinkParametersDto();
        List<AfricinvestEntityEnumType> enumList = Arrays.stream(AfricinvestEntityEnumType.values())
                .collect(Collectors.toList());
        dynamicLinkParametersDto.setEntityTypes(enumList);

        List<String> relationTypes = userDynamicLinkRepository.findAllDistinctSubTypes();
        dynamicLinkParametersDto.setRelationTypes(relationTypes);

        List<String> entityNames = userDynamicLinkRepository.findAllDistinctEntityNames();
        dynamicLinkParametersDto.setEntityNames(entityNames);

        return dynamicLinkParametersDto;
    }

    /**
     * Finds categories or subcategories that match any name in the provided list (case-insensitive).
     *
     * @param names the list of category/subcategory names to search for
     * @return a list of DynamicCategoryDto containing matching categories or subcategories
     */
    @Override
    public List<DynamicCategoryDto> findCategoriesByNames(List<String> names) {
        if (names == null || names.isEmpty()) {
            return Collections.emptyList();
        }

        // Normalize search names to lowercase for case-insensitive comparison
        Set<String> lowerNames = names.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        // Get all categories using the existing method
        ResponseEntity<List<DynamicCategoryDto>> response = getAllCategories();
        if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
            return Collections.emptyList();
        }

        List<DynamicCategoryDto> allCategories = response.getBody();

        return allCategories.stream()
                .filter(dto -> lowerNames.contains(dto.getCategory().toLowerCase())
                        || dto.getSubCategory().stream()
                        .anyMatch(sub -> lowerNames.contains(sub.toLowerCase())))
                .map(dto -> {
                    // Keep only matching subcategories
                    Set<String> matchingSubs = dto.getSubCategory().stream()
                            .filter(sub -> lowerNames.contains(sub.toLowerCase()))
                            .collect(Collectors.toSet());

                    return new DynamicCategoryDto(dto.getCategory(),
                            matchingSubs.isEmpty() ? dto.getSubCategory() : matchingSubs);
                })
                .collect(Collectors.toList());
    }

    private boolean isOppositeProvided(Optional<BidirectionalRelation> bidirectionalRelation) {
        return bidirectionalRelation.isPresent() && bidirectionalRelation.get().getOpposite() != null
                && bidirectionalRelation.get().getOpposite().getRelationOwner() != null;
    }

    private Map<String, DynamicCategoryDto> getStaticCategoriesMap() {
        Map<String, DynamicCategoryDto> staticCategoriesMap = new HashMap<>();
        Set<StaticCategory> CategorySet =
                iStaticCategoryRepository.findAll().stream().collect(Collectors.toSet());
        for (StaticCategory category : CategorySet) {
            if (!isDynamicCategoryPresent(staticCategoriesMap, category.getValue())) {

                DynamicCategoryDto dynamicCategoryDto = new DynamicCategoryDto();
                dynamicCategoryDto.setCategory(category.getValue());
                Set<String> subTypeSet = new HashSet<>();

                if (category.getSubCategories() != null) {
                    subTypeSet.addAll(category.getSubCategories());
                }
                dynamicCategoryDto.setSubCategory(subTypeSet);
                staticCategoriesMap.put(category.getValue(), dynamicCategoryDto);
            } else {
                staticCategoriesMap.get(category.getValue()).getSubCategory().addAll(category.getSubCategories());
            }
        }
        return staticCategoriesMap;
    }

    private Map<String, DynamicCategoryDto> getDynamicCategoryDtoMap() {
        Map<String, DynamicCategoryDto> map = new HashMap<>();
        List<Tuple> CategoryTuple = this.dynamicLinkRepo.findAllLinkType();
        for (Tuple tuple : CategoryTuple) {
            String linkType = (String) tuple.get("linkType");
            String linkSubType = (String) tuple.get("linkSubType");

            if (!isDynamicCategoryPresent(map, linkType)) {

                DynamicCategoryDto dynamicCategoryDto = new DynamicCategoryDto();
                dynamicCategoryDto.setCategory(linkType);
                Set<String> subTypeList = new HashSet<>();
                if (linkSubType != null) {
                    subTypeList.add(linkSubType);
                }
                dynamicCategoryDto.setSubCategory(subTypeList);
                map.put(linkType, dynamicCategoryDto);
            } else {
                map.get(linkType).getSubCategory().add(linkSubType);
            }
        }
        return map;
    }

    private boolean isDynamicCategoryPresent(Map<String, DynamicCategoryDto> map, String linkType) {
        return map.keySet().contains(linkType);
    }

    private ResultListWrapper<DynamicRelationDto> calculatePaginationForDynamicLink(
            Integer itemPerPage,
            Long bidirectionalId,
            Integer pageNumber,
            Specification<BidirectionalRelation> bidirectionalRelationSpecification,
            Specification<DynamicLink> dynamicLinkSpecification,
            PageRequest pageRequestDynamicLink,
            PageRequest pageRequestBidirectionalRelation, Long dynamicLinkId) {

        List<DynamicRelationDto> resultList = new ArrayList<>();
        ResultListWrapper<DynamicRelationDto> resultListWrapper = null;

        Long bidirectionalRelationResultCount =
                bidirectionalRelationRepository.findElementNumbers(bidirectionalId);
        Integer dynamicLinkResultCount = dynamicLinkRepo.findDynamicLinkNumber(dynamicLinkId);
        if (!isDefaultPaginationExecuted(pageNumber, itemPerPage, bidirectionalRelationResultCount)) {
            Long lastPageSlice = calculatePageSlice(itemPerPage, bidirectionalRelationResultCount);
            if (isItTheLastPage(itemPerPage, pageNumber, bidirectionalRelationResultCount)) {
                return getMergedPageFromFirstAndSecondBook(
                        itemPerPage,
                        bidirectionalRelationSpecification,
                        dynamicLinkSpecification,
                        pageRequestBidirectionalRelation,
                        resultList,
                        lastPageSlice);
            } else {

                return getNewPageFromSecondBook(
                        itemPerPage,
                        pageNumber,
                        dynamicLinkSpecification,
                        bidirectionalRelationResultCount,
                        lastPageSlice,
                        resultList,
                        dynamicLinkResultCount);
            }
        } else {
            resultListWrapper =
                    getPageForFirstBook(
                            bidirectionalRelationSpecification,
                            dynamicLinkSpecification,
                            pageRequestDynamicLink,
                            pageRequestBidirectionalRelation,
                            resultList);
        }
        return resultListWrapper;
    }

    private ResultListWrapper<DynamicRelationDto> getNewPageFromSecondBook(
            Integer itemPerPage,
            Integer pageNumber,
            Specification<DynamicLink> dynamicLinkSpecification,
            Long bidirectionalRelationResultCount,
            Long lastPageSlice,
            List<DynamicRelationDto> resultList,
            Integer dynamicLinkResultCount) {
        ResultListWrapper<DynamicRelationDto> resultListWrapper;
        Long lastSlicedPage = calculateLastPageNumber(itemPerPage, bidirectionalRelationResultCount);

        Long firstPageNumber = mapPageNumber(pageNumber, lastSlicedPage);
        Long secondPageNumber = firstPageNumber + 1;
        Page<DynamicLink> dynamicLinkFirstPage =
                dynamicLinkRepo.findAll(
                        dynamicLinkSpecification,
                        PageRequest.of(Math.toIntExact(firstPageNumber), itemPerPage));
        Page<DynamicLink> dynamicLinkSecondPage =
                dynamicLinkRepo.findAll(
                        dynamicLinkSpecification,
                        PageRequest.of(Math.toIntExact(secondPageNumber), itemPerPage));

        fillFirstPage(lastPageSlice, resultList, dynamicLinkFirstPage);
        fillSecondPage(lastPageSlice, resultList, dynamicLinkSecondPage, lastSlicedPage);

        resultListWrapper =
                new ResultListWrapper<>(
                        dynamicLinkResultCount + bidirectionalRelationResultCount, resultList);
        return resultListWrapper;
    }

    private void fillSecondPage(
            Long lastPageSlice,
            List<DynamicRelationDto> resultList,
            Page<DynamicLink> dynamicLinkSecondPage,
            Long lastSlicedPage) {
        if (!dynamicLinkSecondPage.getContent().isEmpty()) {
            if (dynamicLinkSecondPage.getContent().size() > lastPageSlice - 1) {
                dynamicLinkSecondPage
                        .getContent()
                        .subList(0, (int) (lastPageSlice - 1))
                        .forEach(
                                dynamicLink ->
                                        resultList.add(dynamicLinkMapper.dynamicLinkToDynamicRelationDto(dynamicLink)));
            } else {
                dynamicLinkSecondPage
                        .getContent()
                        .forEach(
                                dynamicLink ->
                                        resultList.add(dynamicLinkMapper.dynamicLinkToDynamicRelationDto(dynamicLink)));
            }
        }
    }

    private void fillFirstPage(
            Long lastPageSlice,
            List<DynamicRelationDto> resultList,
            Page<DynamicLink> dynamicLinkFirstPage) {
        if (!dynamicLinkFirstPage.getContent().isEmpty()) {
            if (lastPageSlice < dynamicLinkFirstPage.getContent().size()) {
                dynamicLinkFirstPage
                        .getContent()
                        .subList(
                                Math.toIntExact(lastPageSlice),
                                Math.toIntExact(dynamicLinkFirstPage.getContent().size()))
                        .forEach(
                                dynamicLink ->
                                        resultList.add(dynamicLinkMapper.dynamicLinkToDynamicRelationDto(dynamicLink)));
            } else {
                dynamicLinkFirstPage
                        .getContent()
                        .forEach(
                                dynamicLink ->
                                        resultList.add(dynamicLinkMapper.dynamicLinkToDynamicRelationDto(dynamicLink)));
            }
        }
    }

    private ResultListWrapper<DynamicRelationDto> getMergedPageFromFirstAndSecondBook(
            Integer itemPerPage,
            Specification<BidirectionalRelation> bidirectionalRelationSpecification,
            Specification<DynamicLink> dynamicLinkSpecification,
            PageRequest pageRequestBidirectionalRelation,
            List<DynamicRelationDto> resultList,
            Long lastPageSlice) {
        List<DynamicLinkDto> bidirectionalRelationsByEntityId;
        ResultListWrapper<DynamicRelationDto> resultListWrapper;
        Page<DynamicLink> dynamicLinks =
                dynamicLinkRepo.findAll(dynamicLinkSpecification, PageRequest.of(0, itemPerPage));
        List<DynamicLink> dynamicLinksList = new ArrayList<>(dynamicLinks.getContent());

        Page<BidirectionalRelation> bidirectionalRelations =
                bidirectionalRelationRepository.findAll(
                        bidirectionalRelationSpecification, pageRequestBidirectionalRelation);

        bidirectionalRelationsByEntityId =
                bidirectionalRelations.getContent().stream()
                        .map(parameterMapper::bidirectionalRelationToDynamicLinkDto)
                        .toList();

        bidirectionalRelationsByEntityId.forEach(
                dynamicLinkDto -> {
                    DynamicRelationDto dynamicRelationDto =
                            dynamicLinkMapper.dynamicLinkDtoToBidirectionalRelationDto(dynamicLinkDto);
                    dynamicRelationDto.setBidirectional(true);
                    resultList.add(dynamicRelationDto);
                });
        if (!dynamicLinksList.isEmpty()) {
            if (dynamicLinksList.size() - Math.toIntExact(lastPageSlice) > 0) {
                dynamicLinksList
                        .subList(0, Math.toIntExact(lastPageSlice))
                        .forEach(
                                dynamicLink ->
                                        resultList.add(dynamicLinkMapper.dynamicLinkToDynamicRelationDto(dynamicLink)));
            } else {
                dynamicLinksList.forEach(
                        dynamicLink ->
                                resultList.add(dynamicLinkMapper.dynamicLinkToDynamicRelationDto(dynamicLink)));
            }
        }

        resultListWrapper =
                new ResultListWrapper<>(
                        dynamicLinks.getTotalElements() + bidirectionalRelations.getTotalElements(),
                        resultList);
        return resultListWrapper;
    }

    private ResultListWrapper<DynamicRelationDto> getPageForFirstBook(
            Specification<BidirectionalRelation> bidirectionalRelationSpecification,
            Specification<DynamicLink> dynamicLinkSpecification,
            PageRequest pageRequestDynamicLink,
            PageRequest pageRequestBidirectionalRelation,
            List<DynamicRelationDto> resultList) {
        ResultListWrapper<DynamicRelationDto> resultListWrapper;
        List<DynamicLinkDto> bidirectionalRelationsByEntityId;
        Page<DynamicLink> dynamicLinks =
                dynamicLinkRepo.findAll(dynamicLinkSpecification, pageRequestDynamicLink);
        List<DynamicLink> dynamicLinksList = new ArrayList<>(dynamicLinks.getContent());
        Page<BidirectionalRelation> bidirectionalRelations =
                bidirectionalRelationRepository.findAll(
                        bidirectionalRelationSpecification, pageRequestBidirectionalRelation);

        bidirectionalRelationsByEntityId =
                bidirectionalRelations.getContent().stream()
                        .map(parameterMapper::bidirectionalRelationToDynamicLinkDto)
                        .toList();

        bidirectionalRelationsByEntityId.forEach(
                dynamicLinkDto -> {
                    DynamicRelationDto dynamicRelationDto =
                            dynamicLinkMapper.dynamicLinkDtoToBidirectionalRelationDto(dynamicLinkDto);
                    dynamicRelationDto.setBidirectional(true);
                    resultList.add(dynamicRelationDto);
                });

        dynamicLinksList.forEach(
                dynamicLink ->
                        resultList.add(dynamicLinkMapper.dynamicLinkToDynamicRelationDto(dynamicLink)));
        resultListWrapper =
                new ResultListWrapper<>(
                        dynamicLinks.getTotalElements() + bidirectionalRelations.getTotalElements(),
                        resultList);
        return resultListWrapper;
    }

    private Long mapPageNumber(Integer pageNumber, Long lastSlicedPage) {

        return pageNumber - lastSlicedPage - 1;
    }

    private Long calculateLastPageNumber(Integer itemPerPage, Long bidirectionalRelationResultCount) {
        return bidirectionalRelationResultCount / itemPerPage + 1;
    }

    private boolean isItTheLastPage(
            Integer itemPerPage, Integer pageNumber, Long bidirectionalRelationResultCount) {
        return bidirectionalRelationResultCount / itemPerPage == pageNumber - 1;
    }

    private Long calculatePageSlice(Integer itemPerPage, Long bidirectionalRelationResultCount) {
        return itemPerPage - (bidirectionalRelationResultCount % itemPerPage);
    }

    private boolean isDefaultPaginationExecuted(
            Integer pageNumber, Integer itemPerPage, Long bidirectionalRelationResultCount) {
        return (bidirectionalRelationResultCount / itemPerPage) >= pageNumber;
    }
}
