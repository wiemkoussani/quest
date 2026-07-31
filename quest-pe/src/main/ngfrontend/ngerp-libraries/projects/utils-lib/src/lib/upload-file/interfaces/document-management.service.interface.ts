import { Observable } from 'rxjs';
import { EventEmitter } from '@angular/core';

export interface DocumentManagementServiceInterface {
  data: any;
  onSingleDocumentUploaded: EventEmitter<any>;
  droppedFiles: any;
  showProgressBar: boolean;
  multiDocProgressBar: boolean;
  progressBarValue: number;
  showIndeterminateProgressBar: boolean;
  fundDocumentDto: any;
  selectedCategories: any[];
  editDocument(item?: Document);
  updateDocuments(result: any, documents: any[]);
  updateFile(item: any);
  editDocumentWithSave(index);
  editDocumentWithNoSave(index);
  createEditDocumentWithNoSave(index, container);
  handleUploadFinished(docCount: any);
  autoFillEdmFieldsUsingAi(documentId: number);
  delay(ms);
  autoFillMultiEdmFieldsUsingAi(documentId: number): Observable<any>;
  editDocumentWithNoSave(index, afterUploadMode?: boolean);
}
