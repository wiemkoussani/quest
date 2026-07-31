import { Component, Inject, Input, OnInit } from '@angular/core';
import { CustomField } from 'models-lib';
import { FormBuilderServiceInterface } from '../../../../interfaces/form-builder-service.interface';

@Component({
  selector: 'lib-retrieved-custom-field',
  templateUrl: './retrieved-custom-field.component.html',
  styleUrls: ['./retrieved-custom-field.component.css'],
})
export class RetrievedCustomFieldComponent implements OnInit {
  @Input() fieldInfo: CustomField;
  @Input() entity: any;
  fieldValue: any = {};

  constructor(@Inject('FormBuilderService') private formBuilderService: FormBuilderServiceInterface) {}

  ngOnInit(): void {
    if (this.fieldInfo.retrievedOverviewField != null && this.entity != null) {
      this.formBuilderService
        .getMandatoryFieldByMandatoryFieldsEnum(
          this.entity.id,
          this.fieldInfo.retrievedOverviewField.mandatoryFieldsEnum,
        )
        .subscribe((res) => {
          this.fieldValue = res;
          if (this.fieldValue?.fieldType == 'Date')
            this.fieldValue.value = new Date(this.fromUTCtoLocale(this.fieldValue.value));
        });
    }
  }

  private fromUTCtoLocale(timestamp: number): Date {
    return new Date(timestamp + new Date(timestamp).getTimezoneOffset() * 60 * 1000);
  }
}
