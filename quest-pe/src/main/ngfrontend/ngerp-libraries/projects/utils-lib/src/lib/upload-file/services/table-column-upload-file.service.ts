import { Injectable } from '@angular/core';
import { TableColumn } from 'models-lib';

@Injectable({ providedIn: 'root' })
export class TableColumnUploadFileService {
  public static isReadOnly = false;
  public static isMultiple = false;
  public static data: any = { documents: [{ status: 'empty' }] };
  public static getTableColumnUploadFileServer() {
    return [
      new TableColumn('DOCUMENT.FILE_NAME', 'documentName', 'documentName'),
      new TableColumn('TABLE.RELATED_TO', 'relatedTo', 'relatedTo'),
      new TableColumn('TABLE.CATEGORIES', 'categories', 'categories'),
      new TableColumn('TABLE.YEAR', 'year', 'year'),
      new TableColumn('Description', 'description', 'description'),
      new TableColumn(
        'TABLE.UPLOADER',
        'uploader',
        'uploader',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        !(this.isReadOnly && !this.isMultiple),
      ),
      new TableColumn(
        'TABLE.UPLOAD_DATE',
        'uploadDate',
        'uploadDate',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        !(this.isReadOnly && !this.isMultiple),
      ),
      new TableColumn(
        'TABLE.STATUS',
        'status',
        'status',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        !(this.isReadOnly && !this.isMultiple && this.data.documents[0].status != null),
      ),
      new TableColumn(
        'TABLE.REASON_OF_REJECTION',
        'reasonOfRejection',
        'reasonOfRejection',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        !(this.isReadOnly && !this.isMultiple && this.data.documents[0].status != null),
      ),
    ];
  }
}
