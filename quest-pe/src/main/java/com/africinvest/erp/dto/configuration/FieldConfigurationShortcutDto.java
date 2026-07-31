package com.africinvest.erp.dto.configuration;

import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FieldConfigurationShortcutDto {

  private String label;

  private boolean mandatory;

  private boolean displayed;

  private String labelKey;

  private String visibilityKey;

  private Long overviewId;

  private OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum;

  private MandatoryFieldsEnum mandatoryFieldsEnum;

  private CashflowFieldTypeEnum fieldType;

  private boolean staticField;



  public FieldConfigurationShortcutDto(String label, boolean mandatory, boolean displayed,
                                       String labelKey, String visibilityKey, Long overviewId) {
    this.label = label;
    this.mandatory = mandatory;
    this.displayed = displayed;
    this.labelKey = labelKey;
    this.visibilityKey = visibilityKey;
    this.overviewId = overviewId;
  }

  public FieldConfigurationShortcutDto(String label, boolean mandatory, boolean displayed,
                                       String labelKey, String visibilityKey) {
    this.label = label;
    this.mandatory = mandatory;
    this.displayed = displayed;
    this.labelKey = labelKey;
    this.visibilityKey = visibilityKey;
  }
    public FieldConfigurationShortcutDto(String label, boolean mandatory, boolean displayed,
                                         String labelKey, String visibilityKey, CashflowFieldTypeEnum fieldType, boolean staticField) {
        this.label = label;
        this.mandatory = mandatory;
        this.displayed = displayed;
        this.labelKey = labelKey;
        this.visibilityKey = visibilityKey;
        this.fieldType = fieldType;
        this.staticField = staticField;

    }
    public FieldConfigurationShortcutDto(
            String label,
            boolean mandatory,
            boolean displayed,
            String labelKey,
            String visibilityKey,
            Long overviewId,
            OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum,
            MandatoryFieldsEnum mandatoryFieldsEnum
    ) {
        this.label = label;
        this.mandatory = mandatory;
        this.displayed = displayed;
        this.labelKey = labelKey;
        this.visibilityKey = visibilityKey;
        this.overviewId = overviewId;
        this.relatedFieldSetEnum = relatedFieldSetEnum;
        this.mandatoryFieldsEnum = mandatoryFieldsEnum;
    }
}
