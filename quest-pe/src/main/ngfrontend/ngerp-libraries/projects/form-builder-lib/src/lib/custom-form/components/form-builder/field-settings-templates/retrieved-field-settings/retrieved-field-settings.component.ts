import { Component, EventEmitter, Inject, Input, OnInit, Output } from '@angular/core';
import { CustomField, CustomForm } from 'models-lib';
import { OverviewFieldsUtilService } from 'utils-lib';
import { isNil } from 'lodash';
import { ParametersServiceInterface } from '../../../../interfaces/parameters-service.interface';
import { FeatureToggleServiceInterface } from '../../../../interfaces/feature-toggle-service.interface';

@Component({
  selector: 'lib-retrieved-field-settings',
  templateUrl: './retrieved-field-settings.component.html',
  styleUrls: ['./retrieved-field-settings.component.css'],
})
export class RetrievedFieldSettingsComponent implements OnInit {
  @Input() data: {
    customForm: CustomForm;
    pickedField: CustomField;
  };
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  overviewFields: any[] = [];
  overviewFieldsSuggestions: any[] = [];
  relatedOverviewFields: any;

  constructor(
    @Inject('ParametersService') private parametersService: ParametersServiceInterface,
    private overviewFieldsUtilService: OverviewFieldsUtilService,
    @Inject('FeatureToggleService') private featureToggleService: FeatureToggleServiceInterface,
  ) {}

  ngOnInit(): void {
    this.relatedOverviewFields = this.data.pickedField.retrievedOverviewField;
    this.parametersService.getAllOverViewFields(null).subscribe((res) => {
      this.overviewFields = this.filterOverviewFields(res.overviewFieldsDtos);
    });
  }

  cancel() {
    this.dataChangeEvent.emit(null);
    this.closeEvent.emit();
  }

  save() {
    this.data.pickedField.retrievedOverviewField = this.relatedOverviewFields;
    this.dataChangeEvent.emit(this.data);
    this.closeEvent.emit();
  }

  filterOverviewFields(overviewFields: any[]): any[] {
    return overviewFields.filter((overviewField) => {
      if (!isNil(overviewField.mandatoryFieldsEnum)) {
        let fieldInfos = this.overviewFieldsUtilService.getOverviewFieldInformationByKey(
          overviewField.mandatoryFieldsEnum,
        );
        overviewField.visibilityKey = fieldInfos?.visibilityKey;
        overviewField.relatedFieldSetEnum = this.overviewFieldsUtilService.getRelatedFieldSetByKey(
          overviewField.mandatoryFieldsEnum,
        );
        return (
          overviewField.mandatoryFieldsEnum.includes('DYNAMIC') ||
          overviewField.mandatoryFieldsEnum.includes('Custom') ||
          (this.featureToggleService.isVisible(overviewField.visibilityKey) &&
            overviewField.relatedFieldSetEnum != null)
        );
      }
      return false;
    });
  }

  searchOverviewFields(event) {
    if (event.query != '')
      this.overviewFieldsSuggestions = this.overviewFields.filter(
        (a) => a.label.toLowerCase().indexOf(event.query.toLowerCase()) >= 0,
      );
    else this.overviewFieldsSuggestions = [...this.overviewFields];
  }
}
