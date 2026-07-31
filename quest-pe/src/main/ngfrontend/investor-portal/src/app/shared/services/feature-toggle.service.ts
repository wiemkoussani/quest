import { Injectable } from '@angular/core';
import { isNil } from 'lodash';
import { CONFIG } from 'src/environments/config';
import { QuestConfigService } from './quest-config.service';
import { CssService } from './css.service';

@Injectable({
  providedIn: 'root',
})
export class FeatureToggleService {
  constructor(private cssService: CssService, public questConfigService: QuestConfigService) {}

  isEnabled(feature: string) {
    const { features } = CONFIG;
    if (features['*']) {
      return true;
    }
    return features[feature];
  }

  isVisible(key: string): boolean {
    const keys = key.split('.');
    let current = this.questConfigService.visiblityData;

    for (const k of keys) {
      if (current === null || current === undefined) return false;
      current = current[k];
    }

    return current ?? false;
  }

  isApplicable(key: string): boolean {
    let calculationDocumentAsJson = this.questConfigService.calculationModesData;
    let strategyObject = Object.values(calculationDocumentAsJson['strategies']);
    return (
      strategyObject.filter((strategy) => {
        return strategy['id'] == key.split('.')[0] && strategy['value'] == key.split('.')[1];
      }).length > 0
    );
  }

  isEnabledCssClass(cssClass: string) {
    const { cssClasses } = CONFIG;
    return cssClasses[cssClass];
  }

  getCssClass(cssClass: string) {
    return this.cssService.getCssClasses()[cssClass];
  }

  isEnabledFields(field: string) {
    const { fields } = CONFIG;
    return fields[field.split('.')[0]][field.split('.')[1]];
  }

  isEnabledParameter(param: string) {
    const { parameters } = CONFIG;
    if (isNil(parameters[param])) {
      return true;
    }
    return parameters[param];
  }

  // used in libraries
  isErp() {
    return false;
  }
}
