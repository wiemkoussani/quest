import { NoticeImportBloc } from './notice-import-bloc';

export class NoticeImportConfiguration {
  name: string;
  blocs: NoticeImportBloc[];

  constructor() {
    this.blocs = [];
  }
}
