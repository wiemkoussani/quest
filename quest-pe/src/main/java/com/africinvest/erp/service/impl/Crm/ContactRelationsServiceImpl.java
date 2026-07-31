package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ContactRelationMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Relation;
import com.africinvest.erp.dto.crm.RelationDto;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.RelationRepository;
import com.africinvest.erp.service.Crm.IContactRelationsService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ContactRelationsServiceImpl implements IContactRelationsService {

  private final ContactRepository contactRepository;

  private final RelationRepository relationRepository;

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  private final FundRepository fundRepository;

  private final ContactRelationMapper contactRelationMapper;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  @Override
  public List<RelationDto> getRelationsByOwner(Long id) {
    List<RelationDto> dto = new ArrayList<>();
    AfricinvestEntity owner = africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntity(
        africinvestEntitySummaryRepository.findByAfricinvestEntity_Id(id));
    List<Relation> relations = relationRepository.findByRelationOwner(owner);
    for (Relation relation : relations) {
      if (relation.getName() != null) {
        AfricinvestEntitySummary africsummary = africinvestEntitySummaryRepository.findByAfricinvestEntity_Id(
            relation.getName().getId());
        RelationDto relationdto = contactRelationMapper.relationToRelationDto(relation);
        relationdto.setName(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(africsummary));
        dto.add(relationdto);
      }
    }
    return dto;
  }

  @Override
  public RelationDto saveRelation(RelationDto dto, Long owner) {
    AfricinvestEntity relationOwner = africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntity(
        this.africinvestEntitySummaryRepository.findById(owner).get());
    Relation relation = contactRelationMapper.relationDtoToRelation(dto);
    relation.setRelationOwner(relationOwner);
    if (dto.getFund() != null) {
      Fund fund = fundRepository.findById(dto.getFund().getId()).orElse(null);
      relation.setFund(fund);
    }
    Optional<Contact> contact = contactRepository.findById(owner);
    if (contact.isPresent()) {
      contact.get().setAuditRelated(!contact.get().getAuditRelated());
      contactRepository.save(contact.get());
    }

    return contactRelationMapper.relationToRelationDto(relationRepository.save(relation));
  }


  @Override
  public void deleteRelationContact(Long id) {
    // telling contact that a relation is deleted so audit can capture it!
    AfricinvestEntity africinvestEntity = relationRepository.findById(id).get().getRelationOwner();
    Contact contact = contactRepository.findById(africinvestEntity.getId()).get();
    contact.setAuditRelated(!contact.getAuditRelated());
    contactRepository.save(contact);
    relationRepository.deleteById(id);
  }
}
