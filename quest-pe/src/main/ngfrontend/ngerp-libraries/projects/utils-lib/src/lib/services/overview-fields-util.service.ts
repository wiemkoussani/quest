import { Inject, Injectable } from '@angular/core';
import { OverviewFieldsConfigurationsMap, OverviewFieldsState, OverviewFieldsetEnum } from 'models-lib';
import { isNil } from 'lodash';
import { FeatureToggleServiceInterface } from '../sectors-tree-directive/interfaces/feature-toggle-service.interface';

@Injectable({
  providedIn: 'root',
})
export class OverviewFieldsUtilService {
  overviewFieldsPropertyToKeysMap: Map<string, string> = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
  keysToOverviewFieldsPropertyMap = new Map<string, string>(
    Array.from(this.overviewFieldsPropertyToKeysMap.entries()).map(([key, value]) => [value, key]),
  );
  overviewConfig: any;
  fieldSets: any = Object.values(OverviewFieldsetEnum);
  fieldsSubsets: any = ['ALL_FIELDS', 'DEAL_MAIN_TERMS', 'COMPANY_MAIN_TERMS', 'DEAL_MAIN_INFORMATION'];
  fieldSetsWithRelatedFields: any;
  overviewFieldsDefinition: any;

  constructor(
    @Inject('CONFIG_OVERVIEW') private config: any,
    @Inject('FeatureToggleService') public featureToggleService: FeatureToggleServiceInterface,
  ) {
    this.overviewConfig = config;
    this.fieldSetsWithRelatedFields = JSON.parse(JSON.stringify(config.FieldSetsConfig));
    this.overviewFieldsDefinition = JSON.parse(JSON.stringify(config.FieldsConfig));
  }

  getKeysConfiguration(fieldsetFieldsConfig: any) {
    let config: any = {};
    // callbackfn: (value: string, key: string, map: Map<string, string>)
    this.overviewFieldsPropertyToKeysMap.forEach((key, property) => {
      if (fieldsetFieldsConfig[key] != null && fieldsetFieldsConfig[key]) {
        config[key] = true;
      } else config[key] = false;
    });
    return config;
  }

  hasUnfilledKeys(fields: any) {
    let result: boolean = false;
    this.overviewFieldsPropertyToKeysMap.forEach((key, value) => {
      if (
        fields[key] == true &&
        ((this.overviewFieldsDefinition[key] != undefined &&
          this.overviewFieldsDefinition[key].visibilityKey != null &&
          this.featureToggleService.isVisible(this.overviewFieldsDefinition[key].visibilityKey) == true) ||
          this.overviewFieldsDefinition[key].visibilityKey == null)
      )
        result = true;
    });
    return result;
  }

  getUnfilledKeys(fields: any) {
    let result = [];
    this.overviewFieldsPropertyToKeysMap.forEach((key, value) => {
      if (
        fields[key] == true &&
        ((this.overviewFieldsDefinition[key] != undefined &&
          this.overviewFieldsDefinition[key].visibilityKey != null &&
          this.featureToggleService.isVisible(this.overviewFieldsDefinition[key].visibilityKey) == true) ||
          this.overviewFieldsDefinition[key].visibilityKey == null)
      )
        result.push(key);
    });
    return result;
  }
  getRelatedFieldSetByKey(fullKey: any) {
    const key = fullKey.slice(fullKey.indexOf('_') + 1);

    let result: string;
    this.fieldSets.forEach((fieldSet) => {
      this.fieldsSubsets.forEach((fieldsSubset) => {
        if (
          !isNil(this.fieldSetsWithRelatedFields[fieldSet]) &&
          !isNil(this.fieldSetsWithRelatedFields[fieldSet][fieldsSubset]) &&
          this.fieldSetsWithRelatedFields[fieldSet][fieldsSubset][key]
        ) {
          result = fieldSet;
          return result;
        }
      });
      return result;
    });
    return result;
  }
  getOverviewFieldInformationByKey(fullKey: any) {
    const key = fullKey.slice(fullKey.indexOf('_') + 1);

    return this.overviewFieldsDefinition[key];
  }

  isDisplayedFieldsetByVisibilityMatrix(
    fieldsetName: string,
    fieldSubSetName: string,
    overviewFieldsState: OverviewFieldsState,
  ) {
    let result: boolean = false;
    let fieldSetFieldsConf = this.getKeysConfiguration(this.fieldSetsWithRelatedFields[fieldsetName][fieldSubSetName]);
    // callbackfn: (value: string, key: string, map: Map<string, string>)
    this.overviewFieldsPropertyToKeysMap.forEach((key, property) => {
      // fieldSetFieldsConf[key]: Key is set true in FieldSetsConfig in CONFIG overviewConfig
      // overviewFieldsDefinition[key].visibilityKey: VisibilityKey of key FieldsConfig in CONFIG overviewConfig is set true in Quest Config
      // overviewFieldsState[property].displayed: Set to displayed in visibility matrix for that workflow
      if (
        fieldSetFieldsConf[key] &&
        this.featureToggleService.isVisible(this.overviewFieldsDefinition[key].visibilityKey) &&
        overviewFieldsState[property].displayed
      )
        result = true;
    });
    return result;
  }
}
