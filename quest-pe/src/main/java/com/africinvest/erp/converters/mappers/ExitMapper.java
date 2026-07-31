package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.company.ExitOutlook;
import com.africinvest.erp.domain.company.ExpectedExitsOutlook;
import com.africinvest.erp.domain.company.TodoItem;
import com.africinvest.erp.domain.deal.ExitTerm;
import com.africinvest.erp.dto.company.ExitOutlookDto;
import com.africinvest.erp.dto.company.ExpectedExitOutlookDto;
import com.africinvest.erp.dto.company.TodoItemDto;
import com.africinvest.erp.dto.deal.ExitTermDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class, CurrencyMapper.class,
    SubmittedFormMapper.class, CommonMapperService.class,
    DocumentMapper.class})

public interface ExitMapper {


  @Mapping(target = "dateStartProcess", source = "startProcessDate")
  @Mapping(target = "nextStep", ignore = true)
  ExitOutlook exitOutlookDtoToExitOutlook(ExitOutlookDto dto);


  @Mapping(target = "startProcessDate", source = "dateStartProcess")
  @Mapping(target = "expectedExitOutlookList", source = "expectedExitsOutlookList")
  ExitOutlookDto exitOutlookToExitOutlookDto(ExitOutlook exit);


  TodoItemDto todoItemToTodoItemDto(TodoItem todoItem);


  @Mapping(target = "asOfDate", source = "asOfDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "documents", ignore = true)
  ExitTerm exitTermDtoToExitTerm(ExitTermDto dto);


  @Mapping(target = "asOfDate", source = "asOfDate", qualifiedByName = "convertDateToTimestamp")
  ExitTermDto exitTermToExitTermDto(ExitTerm exit);


  @Mapping(target = "startProcessDate", source = "dateStartProcess")
  ExpectedExitOutlookDto expectedExitsOutlookToExpectedExitOutlookDto(
      ExpectedExitsOutlook expectedExitsOutlook);


  @Mapping(target = "dateStartProcess", source = "startProcessDate")
  ExpectedExitsOutlook expectedExitOutlookDtoToExpectedExitOutlook(ExpectedExitOutlookDto dto);

  @Named("copyExitOutlook")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "deal", ignore = true)
  @Mapping(target = "nextStep", ignore = true)
  @Mapping(target = "expectedExitsOutlookList", ignore = true)
  @Mapping(target = "submittedCustomFields", ignore = true)
  ExitOutlook copyExitOutlook(ExitOutlook exitOutlook);

  @Named("copyExpectedExitsOutlook")
  @Mapping(target = "id", ignore = true)
  ExpectedExitsOutlook copyExpectedExitsOutlook(ExpectedExitsOutlook expectedExitsOutlook);

  @Named("copyTodoItem")
  @Mapping(target = "id", ignore = true)
  TodoItem copyTodoItem(TodoItem todoItem);


  @Named("copyExitTerm")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "deal", ignore = true)
  @Mapping(target = "documents", ignore = true)
  ExitTerm copyExitTerm(ExitTerm exitTerm);

}
