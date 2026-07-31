import { Injectable, PipeTransform } from '@angular/core';
import { FooterFieldConfig, TableColumn } from 'models-lib';
@Injectable({
  providedIn: 'root',
})
export class GeneralConfigUtils {
  public static getFieldValue(entity: unknown, fieldAccessor: string): any {
    fieldAccessor.split('.').forEach((field) => {
      let key = field.trim();
      entity = entity?.[key]; //optional chaining
    });
    return entity;
  }

  public static getEntityFieldWithTransformer(entity: unknown, filed: string, transformer?: PipeTransform): string {
    return transformer ? transformer.transform(this.getFieldValue(entity, filed)) : this.getFieldValue(entity, filed);
  }

  public static transformField(filed: string, transformer?: PipeTransform): string {
    return transformer ? transformer.transform(filed) : null;
  }

  public static getFieldTransformedValue(
    footerFieldConfigs: Partial<FooterFieldConfig>[],
    tableColumn: TableColumn,
    entity?: unknown,
  ): string {
    /**
     * access the field of the entity then transform it (footer-feature)
     */
    let fieldConfig = footerFieldConfigs.find((footerConfig) => footerConfig.template === tableColumn.template);
    let entityField = this.getFieldValue(entity, fieldConfig.field);
    if (fieldConfig.formatter && fieldConfig.transformerParam && entity) {
      return fieldConfig.formatter.transform(entityField, fieldConfig.transformerParam);
    }
    if (fieldConfig.formatter && fieldConfig.transformerParam) {
      return fieldConfig.formatter.transform(entityField, fieldConfig.transformerParam);
    }
    if (fieldConfig.formatter) {
      return fieldConfig.formatter.transform(entityField);
    }
    return fieldConfig.field;
  }
}
