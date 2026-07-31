import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AppConstants } from 'utils-lib';
import { environment } from '../../../environments/environment';
import { firstValueFrom } from 'rxjs';
import { CONFIG } from '../../../environments/config';

export interface CssProperties {
  cssClasses: { [key: string]: string };
  cssLoginConfig: Record<number, { id: string; value: string }>;
}

@Injectable({
  providedIn: 'root',
})
export class CssService {
  cssLoginConfig: any;
  cssClasses: any;
  cssValues: CssProperties;
  private baseUrl: string = environment.questConfigUrl;
  private newCssConfiguration: any;

  constructor(private http: HttpClient) {}
  async fetchCssValuesFromCouchDB(clientName: string): Promise<CssProperties> {
    const url = `${this.baseUrl}${clientName}Css`;
    let cssProperties: CssProperties;
    try {
      cssProperties = await firstValueFrom(this.http.get<CssProperties>(url));
      if(cssProperties==null){
        throw  new Error(`No cssProperties found for ${url}`);
      }
      this.saveCssPropertiesInLocalStorage(cssProperties);
    } catch (error) {
      const savedCss = this.getSavedCssProperties();
      cssProperties = savedCss;
      if (savedCss == null) {
        cssProperties = await this.loadCssBackupConfig(clientName);
      }
    }
    this.setGlobalStyleForLogin(cssProperties);
    return cssProperties;
  }

  private setGlobalStyleForLogin(cssProperties: CssProperties) {
    Object.values(cssProperties.cssLoginConfig).forEach((element) => {
      const cssCustomProperty = this.toCssCustomProperties(element.id);
      document.documentElement.style.setProperty(cssCustomProperty, element.value);
    });
  }

  toCssCustomProperties(key: string): string {
    console.log('hi');
    // Use a regular expression to transform camelCase to kebab-case
    const kebabCaseKey = key.replace(/([a-z])([A-Z])/g, '$1-$2').toLowerCase();
    // Prepend "--" to the kebab-case key
    const customProperty = `--quest-config-${kebabCaseKey}`;
    return customProperty;
  }

  setCssValues(data: CssProperties) {
    this.cssValues = data;
  }

  getCssClasses(): any {
    return this.cssValues?.cssClasses;
  }
  getcssLoginConfig(): any {
    return this.cssValues?.cssLoginConfig;
  }
  saveCssPropertiesInLocalStorage(cssProperties: CssProperties) {
    localStorage.setItem(`${CONFIG['client']}-quest-config-css`, JSON.stringify(cssProperties));
  }
  getSavedCssProperties() {
    return JSON.parse(localStorage.getItem(`${CONFIG['client']}-quest-config-css`));
  }

  private async loadCssBackupConfig(docId: string) {
    try {
      const backupCssConfigurationData = await this.http.get(`assets/css/${docId}Css` + `_staticCss.json`).toPromise();
      this.newCssConfiguration = backupCssConfigurationData;
      const cssClasses = this.newCssConfiguration[0];
      const cssLoginConfig = this.newCssConfiguration[1];
      Object.values(cssLoginConfig).forEach((element: any) => {
        const cssCustomProperty = this.toCssCustomProperties(element.id);
        document.documentElement.style.setProperty(cssCustomProperty, element.value);
      });
      return { cssClasses, cssLoginConfig };
    } catch (error) {
      console.error('Failed to load data from the backup file.');
      return null;
    }
  }
}
