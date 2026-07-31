import { Injectable } from '@angular/core';
import { CONFIG } from 'src/environments/config';
import { isNil } from 'lodash';
import { QuestConfigService } from './quest-config.service';
import { CssService } from './css.service';

@Injectable({
  providedIn: 'root',
})
export class FeatureToggleService {
  constructor(private questConfigService: QuestConfigService, private cssService: CssService) {}

  isVisible(key: string): boolean {
    const keys = key.split('.');
    let current = this.questConfigService.visiblityData;

    for (const k of keys) {
      if (current === null || current === undefined) return false;
      current = current[k];
    }

    return current;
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

  isEnabled(feature: string) {
    const { features } = CONFIG;
    if (features['*']) {
      return true;
    }

    return features[feature];
  }

  isEnabledTab(tab: string) {
    const { tabs } = CONFIG;
    if (isNil(tabs[tab.split('.')[0]])) {
      return true;
    }
    if (isNil(tabs[tab.split('.')[0]][tab.split('.')[1]])) {
      return true;
    }
    return tabs[tab.split('.')[0]][tab.split('.')[1]];
  }

  isEnabledFields(field: string) {
    const { fields } = CONFIG;
    return fields[field.split('.')[0]][field.split('.')[1]];
  }

  isEnabledCssClass(cssClass: string) {
    const { cssClasses } = CONFIG;
    return cssClasses[cssClass];
  }

  isEnabledParameter(param: string) {
    const { parameters } = CONFIG;
    if (isNil(parameters[param])) {
      return true;
    }

    return parameters[param];
  }

  isCompanyPortal(): boolean {
    return true;
  }

  // used in libraries
  isErp() {
    return false;
  }

  getCssClass(cssClass: string) {
    return this.cssService.getCssClasses()[cssClass];
  }
}
