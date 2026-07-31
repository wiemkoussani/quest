import { NoticeImportConfiguration } from './notice-import-Configuration';

export class NoticeTemplateImportConfiguration {
  nbOfNotices: number;
  noticeConfigurations: NoticeImportConfiguration[];
  fundId: number;

  constructor() {
    this.nbOfNotices = 0;
    this.noticeConfigurations = [];
  }
}
