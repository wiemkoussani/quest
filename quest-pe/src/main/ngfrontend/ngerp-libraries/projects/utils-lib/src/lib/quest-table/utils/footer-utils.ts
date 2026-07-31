import { FooterConfig, FooterFieldConfig, TableColumn } from 'models-lib';
import { GeneralConfigUtils } from './general-config-utils';
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class FooterUtils {
  public static isFooterSpecialVisible(tableColumn: TableColumn, footerConfigs: Partial<FooterFieldConfig>[]) {
    let isTableColumnVisible = !tableColumn.invisible && tableColumn.clientVisible;
    return this.isFooterSpecial(tableColumn, footerConfigs) && isTableColumnVisible;
  }

  public static isFooterForcedToAppearByFeatureToggle(
    tableColumn: TableColumn,
    footerConfigs: Partial<FooterFieldConfig>[],
  ) {
    let footerConfig = footerConfigs.find((footer) => footer.template === tableColumn.template);

    if (footerConfig != null && footerConfig.displayOnCondition != undefined) {
      return footerConfig.displayOnCondition === true;
    }
    return true;
  }

  public static getField(tableColumn: TableColumn, footerConfigs: Partial<FooterFieldConfig>[]) {
    return footerConfigs.find((footer) => footer.template === tableColumn.template).field;
  }

  public static isEmptyFooterVisible(tableColumn: TableColumn, footerConfigs: Partial<FooterFieldConfig>[]) {
    let isTableColumnVisible = !tableColumn.invisible && tableColumn.clientVisible;

    let footerConfig = footerConfigs.find((footer) => footer.template === tableColumn.template);

    let isFooterConfigExistForTemplate = footerConfig != null;
    /**
     * footerConfig.displayOnCondition === false
     * footer forced by featureToggle to be empty
     */
    return !isFooterConfigExistForTemplate && isTableColumnVisible;
  }

  public static getFooterTransformer(tableColumn: TableColumn, footerConfigs: Partial<FooterFieldConfig>[]) {
    let specialColumn = footerConfigs.find((footer) => footer.template === tableColumn.template);
    if (specialColumn) {
      return specialColumn.formatter;
    }
    return null;
  }

  private static isFooterSpecial(tableColumn: TableColumn, footerConfigs: Partial<FooterFieldConfig>[]) {
    let isTableColumnSpecial = footerConfigs.findIndex((footer) => footer.template === tableColumn.template) !== -1;
    return isTableColumnSpecial;
  }
  public static getToolTipTransformedValue(
    footerConfigs: FooterConfig[],
    tableColumn: TableColumn,
    entity?: unknown,
  ): string {
    /**
     * access the tooltip of the entity then transform it (footer-feature)
     */
    let footerConfig = footerConfigs.find((footerConfig) => footerConfig.fieldConfig.template === tableColumn.template);
    let toolTipConfig = footerConfig.toolTipConfig;
    let entityField = GeneralConfigUtils.getFieldValue(entity, footerConfig.fieldConfig.field);

    if (toolTipConfig.toolTipFormatter && toolTipConfig.toolTipTransformerParam) {
      return toolTipConfig.toolTipFormatter.transform(entityField, toolTipConfig.toolTipTransformerParam);
    }
    if (toolTipConfig.toolTipFormatter) {
      return toolTipConfig.toolTipFormatter.transform(entityField);
    }
    return entityField;
  }
}
