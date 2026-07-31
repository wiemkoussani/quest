import { Observable } from 'rxjs';

export interface DocumentsServiceInterface {
  addVersionToDocument(documentId, versionId): Observable<any>;
  saveCapTableDocument(entityId: Number, docId): Observable<any>;
  saveContactDocument(entityId: Number, docId): Observable<any>;
  saveFundRelatedDocument(entityId: Number, docId): Observable<any>;
  saveMissionRequestDocument(entityId: Number, docId): Observable<any>;
  saveMissionDocument(entityId: Number, docId): Observable<any>;
  saveGrantRequestDocument(entityId: Number, docId, status): Observable<any>;
  updateDealDocument(docDto: any, isEsgDocument: boolean, dealId: number, isVersion?: boolean): Observable<any>;
  updateDocument(docDto: any, isEsgDocument: boolean, isVersion?: boolean): Observable<any>;
  saveFundDocument(docDto: any, capTableRelated: boolean): Observable<any>;
  updateFundDocument(docDto: any, isVersion?: boolean): Observable<any>;
  downloadFile(fileId: any): Observable<any>;
  downloadPptxFile(fileId): Observable<any>;
  downloadXlsxFileAsJson(fileId): Observable<any>;
  removeStagingTagFromDocument(docId): Observable<any>;

  autoFillEdmFieldsUsingAi(id): any;
}
