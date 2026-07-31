import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map } from 'rxjs/operators';
import { TranslateLoader } from '@ngx-translate/core';
import { noop, Observable } from 'rxjs';
import { AppConstants } from 'utils-lib';
import { Wording } from 'models-lib';
import { TranslateHttpLoader } from '@ngx-translate/http-loader';
import { environment } from '../../../environments/environment';
import { BaseHttpService } from './base-http.service';

@Injectable({
  providedIn: 'root',
})
export class QuestConfigService extends BaseHttpService implements TranslateLoader {
  public calculationModesData: any;
  public configuration: any;
  public newConfiguration: any;
  public visiblityData: any;
  public englishData: any;
  public frenchData: any;
  public translations: { en?: any; fr?: any } = {};
  private questConfigUrl: string = environment.questConfigUrl;
  public test: Wording;
  constructor(private http: HttpClient) {
    super('');
  }

  async loadNewComponentsConfig(docId: string) {
    const url = `${this.questConfigUrl}${docId}`;
    try {
      await this.http
        .get(url)
        .pipe(
          map((res: any) => res),
          map((newConfigurationData: any) => {
            this.newConfiguration = newConfigurationData;
            this.visiblityData = this.transformToNestedVisibility(this.newConfiguration);
            this.frenchData = this.transformToNestedLanguage(this.newConfiguration, 'french');
            this.englishData = this.transformToNestedLanguage(this.newConfiguration, 'english');
          }),
        )
        .toPromise();
    } catch {
      console.log('Error retrieving data from Quest_Config server');
      await this.loadBackupConfig(docId);
    }
  }

  private async loadBackupConfig(docId: string) {
    try {
      const backupConfigurationData = await this.http.get(`assets/i18n/${docId}_static.json`).toPromise();
      console.log(backupConfigurationData);

      this.newConfiguration = backupConfigurationData;
      this.visiblityData = this.transformToNestedVisibility(this.newConfiguration);
      this.frenchData = this.transformToNestedLanguage(this.newConfiguration, 'french');
      this.englishData = this.transformToNestedLanguage(this.newConfiguration, 'english');
    } catch (error) {
      console.error('Failed to load data from the backup file.');
    }
  }

  //This function extracts the visibility field from the fetched document
  transformToNestedVisibility(data: Record<string, any>): Record<string, any> {
    const transformedData: Record<string, any> = {};

    const transformComponent = (component: any) => {
      let transformedComponent: any = component.Visibility;

      if (component.children && component.children.length > 0) {
        transformedComponent = {};
        component.children.forEach((child) => {
          transformedComponent[child.name] = transformComponent(child);
        });
      }

      return transformedComponent;
    };

    Object.values(data).forEach((component) => {
      transformedData[component.name] = transformComponent(component);
    });

    return transformedData;
  }

  //This function extracts the language from the fetched document
  transformToNestedLanguage(data: Record<string, any>, language: string): Record<string, any> {
    const transformedData: Record<string, any> = {};

    const transformComponent = (component: any) => {
      let transformedComponent: any = component.Wording[language];

      if (component.children && component.children.length > 0) {
        transformedComponent = {};
        component.children.forEach((child) => {
          transformedComponent[child.name] = transformComponent(child);
        });
      }

      return transformedComponent;
    };

    Object.values(data).forEach((component) => {
      if (typeof component != 'string') transformedData[component.name] = transformComponent(component);
    });

    return transformedData;
  }

  //this function get translation documents from database. the format of document's name should be like this "iandp_en" for example
  getTranslation(): Observable<any> {
    const url = `${this.questConfigUrl}lang_iandp`;
    return this.http.get(url);
  }

  HttpLoaderFactory(httpClient: HttpClient) {
    return new TranslateHttpLoader(httpClient, '../../v2/erp-v2/assets/i18n/', '.json');
  }

  async loadNewCalculationModesConfig(docId: string): Promise<void> {
    const questConfigUrl = `${this.questConfigUrl}${docId}_calculationMethods`;
    const questUrl = `${this.baseResourceURI}${'/quest-config/modes'}`;
    try {
      const res: any = await this.http.get(questConfigUrl).toPromise();
      this.calculationModesData = res;
    } catch (error) {
      console.log('Error updating backend data getting backup');
      const res: any = await this.http.get(questUrl).toPromise();
      this.calculationModesData = res;
    }
  }

  updateBackendConfig() {
    const url = `${this.baseResourceURI}${'/quest-config/modes'}`;
    console.log(url);
    this.http
      .put(url, {})
      .toPromise()
      .then((r) => noop())
      .catch((error) => console.log('Error updating backend data', error));
  }
}
