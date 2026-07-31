import { Inject, NgModule, Pipe, PipeTransform } from '@angular/core';
import { AfricinvestEntity, CustomField, CustomFieldTypeEnum, FieldOption, SingularValue } from 'models-lib';
import { NumberFormatPipe } from './number-format.pipe';
import { DatePipe } from '@angular/common';
import { StripHtmlPipe } from './strip-html-tags.pipe';
import { SearchServiceInterface } from '../search-auto-complete/interfaces/search-service-interface';
import { LanguageService } from '../services/language.service';

@Pipe({
  name: 'customFieldValue',
})
export class CustomFieldValuePipe implements PipeTransform {
  constructor(
    @Inject('SearchService') public searchService: SearchServiceInterface,
    private numberFormatPipe: NumberFormatPipe,
    private stripHtmlPipe: StripHtmlPipe,
    private datePipe: DatePipe,
    private languageService: LanguageService,
  ) {}
  get lang(): string {
    return this.languageService.lang;
  }
  transform(values: SingularValue[], fieldInfo: CustomField): any {
    switch (fieldInfo.fieldType) {
      case CustomFieldTypeEnum.dropdown:
      case CustomFieldTypeEnum.radio:
        return this.searchOptionById(values, fieldInfo.options);

      case CustomFieldTypeEnum.multi_select:
        return this.searchSelectedOptions(values, fieldInfo.options);

      case CustomFieldTypeEnum.checkbox:
        return values.length > 0 ? (values[0].value === 'true' ? 'YES' : 'NO') : 'NO';

      case CustomFieldTypeEnum.number:
        return values.length > 0 ? this.numberFormatPipe.transform(values[0].value) : '-';

      case CustomFieldTypeEnum.date:
        return values.length > 0 ? this.datePipe.transform(values[0].value) : '-';

      case CustomFieldTypeEnum.textarea:
        return values.length > 0 ? this.stripHtmlPipe.transform(values[0].value) : '-';

      default:
        return values.length > 0 ? values[0].value : '-';
    }
  }

  searchOptionById(values: SingularValue[], options: FieldOption[]) {
    if (values.length > 0) {
      const optId = Number(values[0].value);
      for (let option of options) {
        if (optId === option.id) {
          return this.lang === 'en' ? option.optionName : option.frenchOptionName;
        }
      }
    }
    return '-';
  }

  searchSelectedOptions(values: SingularValue[], options: FieldOption[]): string {
    const selectIds: number[] = values.map((v) => Number(v.value));

    const optionsList: FieldOption[] = options;
    const result: FieldOption[] = [];
    for (let option of optionsList) {
      if (selectIds.includes(option.id)) {
        result.push(option);
      }
    }
    if (result.length === 0) return '-';
    return result.map((res) => (this.lang === 'en' ? res.optionName : res.frenchOptionName)).join(', ');
  }

  searchSelectedSearchOptions(value: string, fieldInfo: CustomField) {
    let selectedOptions: AfricinvestEntity[] = [];
    const selectedIds: number[] = value.split(',').map((optId) => Number(optId));

    this.searchService.searchEntitiesByTypesAndName('', fieldInfo.relatedTo).subscribe((res: AfricinvestEntity[]) => {
      for (let option of res) {
        if (selectedIds.includes(option.id)) {
          selectedOptions.push(option);
        }
      }
      if (selectedOptions.length === 0) return '-';
      console.log('selectedOptions');
      console.log(selectedOptions.map((res) => res.name).join(', '));
      return selectedOptions.map((res) => res.name).join(', ');
    });
  }
}

@NgModule({
  declarations: [CustomFieldValuePipe],
  exports: [CustomFieldValuePipe],
})
export class CustomFieldValuePipeModule {}
