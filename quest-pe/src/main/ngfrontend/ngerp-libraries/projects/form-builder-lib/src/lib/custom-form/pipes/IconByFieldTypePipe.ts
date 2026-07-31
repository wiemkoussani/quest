import { Pipe, PipeTransform } from '@angular/core';
import { CustomFieldTypeEnum } from 'models-lib';

@Pipe({
  name: 'iconByFieldTypePipe',
  pure: true,
})
export class IconByFieldTypePipe implements PipeTransform {
  transform(value: CustomFieldTypeEnum, showIconText: boolean = false) {
    return showIconText ? this.getIconText(value) : this.findIcon(value);
  }

  findIcon(fieldType: CustomFieldTypeEnum) {
    switch (fieldType) {
      case CustomFieldTypeEnum.email:
        return 'fa fa-envelope';
      case CustomFieldTypeEnum.text:
        return 'fa fa-text-height';
      case CustomFieldTypeEnum.textarea:
        return 'fa fa-paragraph';
      case CustomFieldTypeEnum.phone:
        return 'fa fa-phone';
      case CustomFieldTypeEnum.number:
        return 'fa fa-hashtag';
      case CustomFieldTypeEnum.date:
        return 'pi pi-calendar';
      case CustomFieldTypeEnum.dropdown:
        return 'fa fa-caret-square-o-down';
      case CustomFieldTypeEnum.search:
        return 'pi pi-search';
      case CustomFieldTypeEnum.multi_text:
        return 'fa fa-align-left';
      case CustomFieldTypeEnum.multi_select:
        return 'fa fa-list-ul';
      case CustomFieldTypeEnum.checkbox:
        return 'fa fa-check-square-o';
      case CustomFieldTypeEnum.radio:
        return 'fa fa-check-circle-o';
      case CustomFieldTypeEnum.file:
        return 'fa fa-file';
      case CustomFieldTypeEnum.data_table:
        return 'fa fa-table';
      case CustomFieldTypeEnum.retrieved_field:
        return 'fa fa-link';
      default:
        return '';
    }
  }

  getIconText(fieldType: CustomFieldTypeEnum) {
    const fieldLabel: string = fieldType.replace('_', ' ');
    return fieldLabel.charAt(0).toUpperCase() + fieldLabel.substr(1).toLowerCase();
  }
}
