import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';

export interface QuestConfigServiceInterface {
  configuration: any;
  newConfiguration: any;
  visiblityData: any;
  englishData: any;
  frenchData: any;
  translations: { en?: any; fr?: any };
  baseUrl: string;
  test: any;
  loadNewComponentsConfig(docId: string);
  loadBackupConfig(docId: string);
  transformToNestedVisibility(data: Record<string, any>): Record<string, any>;
  transformToNestedLanguage(data: Record<string, any>, language: string): Record<string, any>;
  getTranslation(): Observable<any>;
  HttpLoaderFactory(httpClient: HttpClient);
}
