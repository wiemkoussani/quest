package com.africinvest.erp.service.impl.relations;

import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.relations.BidirectionalRelation;
import com.africinvest.erp.dto.relations.BidirectionalRelationDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.repository.relations.BidirectionalRelationRepository;
import com.africinvest.erp.service.relations.IBidirectionalRelationService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BidirectionalRelationServiceImpl implements IBidirectionalRelationService {

  private final BidirectionalRelationRepository bidirectionalRelationRepository;
  private final ParameterMapper parameterMapper;

  public BidirectionalRelationServiceImpl(
      BidirectionalRelationRepository bidirectionalRelationRepository,
      ParameterMapper parameterMapper) {
    this.bidirectionalRelationRepository = bidirectionalRelationRepository;
    this.parameterMapper = parameterMapper;
  }

  @Override
  public List<DynamicLinkDto> getBidirectionalRelationsByEntityId(Long entityId) {
    List<BidirectionalRelation> relations = bidirectionalRelationRepository
        .findByRelationOwner_Id(entityId);

    return relations
        .stream()
        .map(parameterMapper::bidirectionalRelationToDynamicLinkDto)
        .toList();
  }

  @Override
  public BidirectionalRelationDto addRelation(BidirectionalRelationDto dto) {
    // Map DTO to the owner entity (we ignored the opposite when mapping)
    BidirectionalRelation ownerEntity = parameterMapper.bidirectionalRelationDtoToBidirectionalRelation(
        dto);

    // Save the owner entity
    BidirectionalRelation savedOwner = bidirectionalRelationRepository.save(ownerEntity);

    // Create the opposite entity
    BidirectionalRelationDto oppositeDto = new BidirectionalRelationDto();
    oppositeDto.setRelationType(dto.getRelationType());
    oppositeDto.setId(dto.getReversedRelationId());
    oppositeDto.setRelationOwner(dto.getRelatedEntity());
    oppositeDto.setOwnerIsOriginalLink(dto.isRelatedEntityIsOriginalLink());
    oppositeDto.setOwnerDescription(dto.getRelatedEntityDescription());

    BidirectionalRelation oppositeEntity = parameterMapper.
        bidirectionalRelationDtoToBidirectionalRelation(oppositeDto);

    // Set up the association between owner and opposite
    savedOwner.setOpposite(oppositeEntity);
    oppositeEntity.setOpposite(savedOwner);

    savedOwner = bidirectionalRelationRepository.save(savedOwner);
    return parameterMapper.bidirectionalRelationToBidirectionalRelationDto(savedOwner);
  }

  @Override
  public void deleteRelation(Long relationId) {
    bidirectionalRelationRepository.deleteById(relationId);
  }

  @Override
  public BidirectionalRelationDto getBidirectionalRelationsByRelationId(Long relationId) {
    BidirectionalRelation bidirectionalRelation = bidirectionalRelationRepository
        .findById(relationId)
        .orElse(null);
    return parameterMapper
        .bidirectionalRelationToBidirectionalRelationDto(bidirectionalRelation);
  }

  @Override
  public BidirectionalRelationDto getBidirectionalRelationsAtSpecificRevisionId(
      Long relationId,
      Integer revisionId
  ) {
    BidirectionalRelation revision = bidirectionalRelationRepository.findAtSpecificRevision(
        relationId, revisionId);
    return parameterMapper.bidirectionalRelationToBidirectionalRelationDto(revision);
  }
}
