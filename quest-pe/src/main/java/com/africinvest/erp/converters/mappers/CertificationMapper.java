package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.esg.Certification;
import com.africinvest.erp.dto.esg.CertificationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)

public interface CertificationMapper {


  CertificationDto certificationToCertificationDto(Certification certification);


  Certification certificationDtoToCertification(CertificationDto certificationDto);

}
