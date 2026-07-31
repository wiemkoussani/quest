package com.africinvest.erp.dto.company;


import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.parameter.MeetingCategoryDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OutlookMeetingParametersDto extends MeetingParametersDto {

  List<MeetingCategoryDto> meetingCategories = new ArrayList<>();

  List<CompanyShortNameDto> companies = new ArrayList<>();

  List<AfricinvestEntityDto> participants = new ArrayList<>();
}
