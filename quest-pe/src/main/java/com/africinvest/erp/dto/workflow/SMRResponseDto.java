package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.checklist.ChecklistInstanceDto;
import com.africinvest.erp.dto.team.TeamMemberDto;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.SMRResponseEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SMRResponseDto {

  private SMRResponseEnum response;
  private List<MandatoryFieldsEnum> missingMandatoryFields = new ArrayList<>();
  private List<TeamMemberDto> missingTeamMembers = new ArrayList<>();
  private ChecklistInstanceDto checklistInstance;
  private List<Long> icApprovalInstrumentTypeDtos = new ArrayList<>();
  private List<Long> subICApprovalInstrumentTypeDtos = new ArrayList<>();

  private List<Long> dynamicDealMainTermDto = new ArrayList<>();

  private List<Long> dynamicCompanyKeyDateDto = new ArrayList<>();

  private ChecklistDataDto checklistData;

  private List<Long> customKeyFigureFields = new ArrayList<>();
  private List<Long> customValuationAtEntryFields = new ArrayList<>();
  private List<Long> customOtherDealInfoFields = new ArrayList<>();
  private List<Long> customDealOverviewFields = new ArrayList<>();

  public boolean hasMissingData() {
    return !getMissingMandatoryFields().isEmpty() || !getDynamicDealMainTermDto().isEmpty()
        || !getDynamicCompanyKeyDateDto().isEmpty()
        || !getSubICApprovalInstrumentTypeDtos().isEmpty() || !getIcApprovalInstrumentTypeDtos().isEmpty();
  }
}
