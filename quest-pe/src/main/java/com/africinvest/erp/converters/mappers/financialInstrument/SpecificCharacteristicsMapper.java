package com.africinvest.erp.converters.mappers.financialInstrument;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.financialInstrument.specificCharacteristics.Convertible;
import com.africinvest.erp.domain.financialInstrument.specificCharacteristics.Participatory;
import com.africinvest.erp.domain.financialInstrument.specificCharacteristics.Preference;
import com.africinvest.erp.dto.financialInstrument.specificCharacteristics.ConvertibleDto;
import com.africinvest.erp.dto.financialInstrument.specificCharacteristics.ParticipatoryDto;
import com.africinvest.erp.dto.financialInstrument.specificCharacteristics.PreferenceDto;
import org.mapstruct.Mapper;


@Mapper(config = GlobalMapperConfig.class)
public interface SpecificCharacteristicsMapper {

  ConvertibleDto convertibleToConvertibleDto(Convertible convertible);

  Convertible convertibleDtoToConvertible(ConvertibleDto convertibleDto);

  ParticipatoryDto participatoryToParticipatoryDto(Participatory participatory);

  Participatory participatoryDtoToParticipatory(ParticipatoryDto participatoryDto);

  PreferenceDto preferenceToPreferenceDto(Preference preference);

  Preference preferenceDtoToPreference(PreferenceDto preferenceDto);

}
