import { Injectable } from '@angular/core';
import { HttpClient, HttpEvent, HttpRequest } from '@angular/common/http';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { compileComponentFromMetadata } from '@angular/compiler';
import { DocumentsFilter } from '../models/documentsFilter';
import { PageQuery, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { isNil } from 'lodash';
import { TableColumn } from '../../utils/models/table-column';
import { TableConfig } from '../quest-documents-list.config';
import { TranslateService } from '@ngx-translate/core';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';
import { DocumentSourceDto } from '../models/documentSourceDto';

@Injectable()
export class DocumentsService extends BaseHttpService {
  fundId;
  revisionId;
  contactId;
  companyId;
  dealId;
  missionId;
  grantId;
  missionRequestId;
  capId;
  esgRelated;
  filter: BehaviorSubject<DocumentsFilter | null> = new BehaviorSubject<DocumentsFilter | null>(new DocumentsFilter());

  constructor(
    private httpClient: HttpClient,
    private toggle: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private translate?: TranslateService,
  ) {
    super('');
  }

  uploadFile(file): Observable<HttpEvent<{}>> {
    let uri = `${this.baseResourceURI}/edm`;
    let formdata: FormData = new FormData();
    formdata.append('file', file);
    const req = new HttpRequest('POST', uri, formdata, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  downloadPptxFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/file/pptx/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.httpClient.get<any>(uri + fileId, options);
  }

  downloadXlsxFileAsJson(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/file/xlsx/json/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri + fileId, options);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.httpClient.get<any>(uri + fileId, options);
  }

  getDocumentsByFundId = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/edm/fund-documents/${this.fundId}`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, currentFilter, options);
  };
  getDocumentsByFundIdAtSpecificRevision = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/edm/fund-documents/${this.fundId}/revision/${this.revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  getCapTableDocumentsByCompanyId = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/edm/documents/cap-tables/${this.capId}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, options);
  };
  getCapTableDocumentsByCompanyIdAtSpecificRevision = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/edm/documents/cap-tables/${this.capId}/revision/${this.revisionId}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };
  removeCaptableDocumentById = (entityId: Number, entytyType: string, documentId: Number): Observable<any> => {
    let uri = `${this.baseResourceURI}/shareholding/cap-tables/v2/document/${entityId}/${documentId}`;
    let options = { ...this.options };
    let params: any = {};
    params.entityType = entytyType;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  };

  saveCapTableDocument(entityId: Number, docId): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/documents/cap-tables/${entityId}/${docId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, options);
  }

  deleteCaptableDocument(entityId: Number, docId): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/documents/cap-tables/${entityId}/${docId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }

  getDocumentsByCompanyIdAndDealId = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/edm/documents/${this.companyId}/${this.dealId}`;
    let options = { ...this.options };
    let currentFilter = this.filter.getValue();
    let params: any = {};
    if (this.esgRelated !== null) {
      params.isEsgDocument = this.esgRelated;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, currentFilter, options);
  };
  getDocumentsByCompanyIdAndDealIdAtSpecificRevision = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/edm/documents/${this.companyId}/${this.dealId}/revision/${this.revisionId}`;
    let options = { ...this.options };
    let params: any = {};
    if (this.esgRelated !== null) {
      params.isEsgDocument = this.esgRelated;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  getDocumentsByCompanyId = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/edm/documents/${this.companyId}`;
    let options = { ...this.options };
    let currentFilter = this.filter.getValue();
    let params: any = {};
    if (this.esgRelated !== null) {
      params.isEsgDocument = this.esgRelated;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, currentFilter, options);
  };
  getDocumentsByCompanyIdAtSpecificRevision = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/edm/documents/${this.companyId}/revision/${this.revisionId}`;
    let options = { ...this.options };
    let params: any = {};
    if (this.esgRelated !== null) {
      params.isEsgDocument = this.esgRelated;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  removeDocumentById = (documentId: Number): Observable<any> => {
    let uri = `${this.baseResourceURI}/edm/documents/${documentId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  };

  public checkJointsOnDelete = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/edm/check-entity-joints/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri + id, options);
  };

  removeAllDocumentsByEntityId(entityId: Number): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/entity/${entityId}/documents`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }

  saveFundDocument(docDto: any, capTableRelated: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/fund-documents`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.capTableRelated = capTableRelated;
    options.params = params;
    return this.httpClient.post<Observable<any>>(uri, docDto, options);
  }

  updateFundDocument(docDto: any, isVersion?: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/fund-documents`;
    let options = { ...this.options };
    let params: any = {};
    options.withCredentials = true;
    if (isVersion != null) params.isVersion = isVersion;
    options.params = params;
    return this.httpClient.put<Observable<any>>(uri, docDto, options);
  }

  updateDocument(docDto: any, isEsgDocument: boolean, isVersion?: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/documents`;
    let options = { ...this.options };
    let params: any = {};
    if (isEsgDocument != null) {
      params.isEsgDocument = isEsgDocument;
    }
    if (isVersion != null) params.isVersion = isVersion;
    options.params = params;
    options.withCredentials = true;
    console.log(docDto);

    return this.httpClient.put<Observable<any>>(uri, docDto, options);
  }

  updateDealDocument(docDto: any, isEsgDocument: boolean, dealId: number, isVersion?: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/documents/${dealId}`;
    let options = { ...this.options };
    let params: any = {};
    if (isEsgDocument !== null) {
      params.isEsgDocument = isEsgDocument;
    }
    if (isVersion != null) params.isVersion = isVersion;
    options.params = params;
    options.withCredentials = true;
    console.log(docDto);
    return this.httpClient.put<Observable<any>>(uri, docDto, options);
  }

  getAccessibleDocumentIds(): Observable<number[]> {
    let uri = `${this.baseResourceURI}/edm/quest/documents/ids`;
    return this.httpClient.get<number[]>(uri);
  }

  getQuestDocuments = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/edm/quest/documents`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any[]>(uri, this.filter.getValue(), options);
  };

  getQuestDocumentsByStatusNotError = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/edm/quest/documents/statusNotError`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any[]>(uri, this.filter.getValue(), options);
  };
  getDocumentsTableColumns = () => {
    let tableColumns = TableConfig.getDocumentsTableColumns(this.toggle);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.DOCUMENT,
      tableColumns,
    );
  };

  getConversationDocumentsTableColumns = () => {
    let tableColumns = TableConfig.getConversationDocumentsTableColumns(this.toggle);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.DOCUMENT,
      tableColumns,
    );
  };

  getGrantDocumentsTableColumns = () => {
    let tableColumns = TableConfig.getGrantDocumentsTableColumns(this.toggle);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.DOCUMENT,
      tableColumns,
    );
  };

  getFundDocumentsTableColumns = () => {
    let tableColumns = TableConfig.getFundDocumentsTableColumns(this.translate);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.FUNDDOCUMENT,
      tableColumns,
    );
  };

  public generateDocumentDeleteTask = (docId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/deals/delete-document-manual-tasks`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, docId, options);
  };

  public getDocumentVersionList(docId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/documents/versions/${docId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public addVersionToDocument(documentId, versionId): Observable<any> {
    let uri = `${this.baseResourceURI}/documents/${documentId}/versions/${versionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<Observable<any>>(uri, options);
  }

  removeStagingTagFromDocument(docId): Observable<any> {
    let uri = `${this.baseResourceURI}/documents/staging/${docId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, options);
  }

  saveContactDocument(entityId: Number, docId): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/documents/${docId}/contacts/${entityId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, options);
  }

  saveFundRelatedDocument(entityId: Number, docId): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/documents/${docId}/fund/${entityId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, options);
  }

  saveMissionRequestDocument(entityId: Number, docId): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/${entityId}/missionRequest/${docId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, options);
  }

  saveMissionDocument(entityId: Number, docId): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/${entityId}/mission/${docId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, options);
  }

  saveGrantRequestDocument(entityId: Number, docId, status): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/${entityId}/grantRequest/${docId}/${status}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, options);
  }

  public getContactDocuments = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/contacts/documents/`;
    let options: any = { ...this.options };
    let currentFilter = this.filter.getValue();

    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;

    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri + this.contactId, currentFilter, options);
  };

  public getMissionRequestDocuments = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/missions/requests/documents/`;
    let currentFilter = this.filter.getValue();
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri + this.missionRequestId, currentFilter, options);
  };
  public getGrantDocuments = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/grant/grants/documents/${this.grantId}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, options);
  };
  public getMissionDocuments = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/missions/documents/page/`;
    let options: any = { ...this.options };
    let currentFilter = this.filter.getValue();
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri + this.missionId, currentFilter, options);
  };
  public getContactDocumentsAtSpecificRevision = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/contacts/documents/revision/`;
    let currentFilter = this.filter.getValue();
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(`${uri + this.contactId}/${this.revisionId}`, currentFilter, options);
  };

  getCompanyDocumentsAtSpecificRevision(
    companyId: Number,
    revisionId: number,
    isEsgDocument: boolean,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/documents/${companyId}/revision/${revisionId}`;
    let options = { ...this.options };
    let params: any = {};
    if (isEsgDocument !== null) {
      params.isEsgDocument = isEsgDocument;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getDocumentPermissionLevel(documentId: number) {
    let uri = `${this.baseResourceURI}/edm/permission/${documentId}`;
    let options = { ...this.options };
    let params: any = {};

    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public fillRelatedToFieldUsingAi(documentId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/documents/related-to/${documentId}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public autoFillEdmFieldsUsingAi(documentId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/documents/${documentId}/ai-autofill`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  public getDocumentsSources(documentSource: DocumentSourceDto): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/documents/sources`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, documentSource, options);
  }
  findBySectionName<T extends { sectionName: string }>(items: T[], sectionName: string): T | undefined {
    return items.find((item) => item.sectionName === sectionName);
  }
  public getAllDocumentsSources(): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/documents/sources/all`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
