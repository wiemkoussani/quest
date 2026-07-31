import { Injectable } from '@angular/core';
import { isNil } from 'lodash';
import { QuestConfigService } from './quest-config.service';
import { CONFIG } from '../../../environments/config';
import { CssService } from './css.service';
import {firstValueFrom} from "rxjs";
import {BaseHttpService} from "./base-http.service";
import {HttpClient} from "@angular/common/http";

@Injectable({
  providedIn: 'root',
})
export class FeatureToggleService extends BaseHttpService {
  constructor(public questConfigService: QuestConfigService, public cssService: CssService, private http: HttpClient) {
    super('');
  }

  isVisible(key: string): boolean {
    let current = this.questConfigService.visiblityData;
    return this.getKeyValue(current, key);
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

  getKeyValue(current: any, key: string): boolean {
    if (!current || !key) return false;
    return key.split('.').reduce((acc, k) => acc?.[k], current) ?? false;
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
    if (isNil(tabs[tab.split('.')[0]])) return true;
    if (isNil(tabs[tab.split('.')[0]][tab.split('.')[1]])) return true;
    return tabs[tab.split('.')[0]][tab.split('.')[1]];
  }

  isEnabledFields(field: string) {
    const { fields } = CONFIG;
    return fields[field.split('.')[0]][field.split('.')[1]];
  }

  getCssClass(cssClass: string) {
    return this.cssService.getCssClasses()[cssClass];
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
    return true;
  }

  isCompanyPortal(): boolean {
    return false;
  }

  /**
   * Loads AI visibility flag and applies a global CSS class.
   * - Adds 'ai-enabled' or 'ai-disabled' to <body>.
   * - Components mark AI elements with 'ai-feature' class.
   * - CSS then hides/shows AI features globally.
   */
  loadAiVisibilityFlag(): void {
    const url = `${this.baseResourceURI}/ai/config/visibility`;

    this.http.get<boolean>(url).subscribe({
      next: (result) => {
        document.body.classList.add(result ? 'ai-enabled' : 'ai-disabled');
      },
      error: (err) => {
        console.error("Error loading AI visibility flag, defaulting to false", err);
        document.body.classList.add('ai-disabled');
      }
    });
  }


}
