import { Injectable } from '@angular/core';
import { HttpClient, HttpEvent } from '@angular/common/http';
import { BaseHttpService } from '../../../services/base-http.service';
import { Observable } from 'rxjs';
import { SavedSearchDto } from '../models/SavedSearchDto';

@Injectable({
  providedIn: 'root',
})
export class SavedSearchService extends BaseHttpService {
  private uri = `${this.baseResourceURI}/saved-search`;

  constructor(private http: HttpClient) {
    super('');
  }

  /**
   * get all the saved search related to a specific type
   * @param savedSearchType
   */
  getAllSavedSearchOfType(savedSearchType: string): Observable<SavedSearchDto[]> {
    let uri = `${this.uri}/all`;
    let options = { ...this.options };
    let params: any = {};
    params.savedSearchType = savedSearchType;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<SavedSearchDto[]>(uri, <Object>options);
  }

  /**
   * every search has a specific :
   * @param searchName  title of the search
   * @param searchContent string that have the json form, that will
   * be converted to an object for a formGroup
   * @param savedSearchType type that should be specific for each formGroup
   */
  saveSearchOfSpecificType(searchName: string, searchContent: string, savedSearchType: string, description: string) {
    let uri = this.uri;
    let options = { ...this.options };
    let params: any = {};
    let body = {
      searchToSave: JSON.stringify(searchContent),
      savedSearchClient: savedSearchType,
      savedSearchName: searchName,
      description,
    };
    options.params = params;
    options.withCredentials = true;
    return this.http.post<any>(uri, body, options);
  }

  deleteSavedSearchById(savedSearchId: number) {
    let options = { ...this.options };
    let params: any = {};
    let uri = this.uri;
    params.savedSearchId = savedSearchId;
    options.params = params;
    return this.http.delete(uri, options);
  }
  updateSavedSearchById(savedSearchId: number, searchName: string, description: string) {
    let options = { ...this.options };
    let params: any = {};
    let uri = this.uri;
    params.savedSearchId = savedSearchId;
    options.params = params;
    let body = {
      savedSearchName: searchName,
      description,
    };

    return this.http.put(uri, body, options);
  }
}
