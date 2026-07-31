import { Document } from 'models-lib';

export class ReachedArtifact {
  artifactName: string;
  state: string;
  document: Document;
  uploader: string;
  uploadDate: Date;
  comment: string;
  updatePermited: boolean = false;

  constructor(
    artifactName: string,
    state: string,
    document: Document,
    uploader: string,
    uploadDate: Date,
    comment: string,
  ) {
    this.artifactName = artifactName;
    this.state = state;
    this.document = document;
    this.uploader = uploader;
    this.uploadDate = uploadDate;
    this.comment = comment;
  }
}
