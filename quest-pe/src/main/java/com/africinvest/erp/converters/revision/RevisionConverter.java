package com.africinvest.erp.converters.revision;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.dto.audit.CustomRevisionEntityDto;
import com.africinvest.erp.dto.audit.RevisionDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.history.Revision;
import org.springframework.stereotype.Component;

import java.util.function.Function;

@Component
public class RevisionConverter<S, T> {

  @Autowired
  private AIUserMapper aiUserMapper;

  public RevisionDto toRevisionDto(Revision revision, Function<Revision<Long, S>, T> f) {
    RevisionDto revisionDto = new RevisionDto();

    revisionDto.setEntity(f.apply(revision));
    revisionDto.setRevisionType(revision.getMetadata().getRevisionType());
    revisionDto.setRevisionEntity(
        toCustomRevisionEntityDto((CustomRevisionEntity) revision.getMetadata().getDelegate()));
    return revisionDto;
  }

  public CustomRevisionEntityDto toCustomRevisionEntityDto(
      CustomRevisionEntity customRevisionEntity) {
    CustomRevisionEntityDto customRevisionEntityDto = new CustomRevisionEntityDto();
    customRevisionEntityDto.setId(customRevisionEntity.getId());
    customRevisionEntityDto.setTimestamp(customRevisionEntity.getTimestamp());
    if (customRevisionEntity.getUser() != null) {
      customRevisionEntityDto.setUser(
          aiUserMapper.aiUsertoAIUserDto(customRevisionEntity.getUser()));
    }
    customRevisionEntityDto.setRevisionDate(customRevisionEntity.getRevisionDate());
    return customRevisionEntityDto;
  }
  public CustomRevisionEntityDto toCustomRevisionEntityModelDto(
          CustomRevisionEntity customRevisionEntity) {
    CustomRevisionEntityDto customRevisionEntityDto = new CustomRevisionEntityDto();
    customRevisionEntityDto.setTimestamp(customRevisionEntity.getTimestamp());
    customRevisionEntityDto.setRevisionDate(customRevisionEntity.getRevisionDate());
    return customRevisionEntityDto;
  }
  public RevisionDto toRevisionModelDto(Revision revision, Function<Revision<Long, S>, T> f) {
    RevisionDto revisionDto = new RevisionDto();
    revisionDto.setEntity(f.apply(revision));
    revisionDto.setRevisionType(revision.getMetadata().getRevisionType());
    revisionDto.setRevisionEntity(
            toCustomRevisionEntityModelDto((CustomRevisionEntity) revision.getMetadata().getDelegate()));
    return revisionDto;
  }

}
