import { Document } from '../documents/document';

export class MessageDocument {
  document: Document;
  fileType: string;

  constructor(document: Document) {
    document.blobPath = null;
    this.document = document;
    this.fileType = null;
  }
}
