export class NoticeInfo {
  fileId: number;
  templateId: number;
  fundId: number;
  type: string;

  constructor(fileId: number, templateId: number, fundId: number, type: string) {
    this.fileId = fileId;
    this.templateId = templateId;
    this.fundId = fundId;
    this.type = type;
  }
}
