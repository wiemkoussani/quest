import { BehaviorSubject } from 'rxjs';

export class DataStream {
  dataStream: BehaviorSubject<any>;
  loadingStream: BehaviorSubject<any>;
  filterStream: BehaviorSubject<any>;

  constructor(
    dataStream: BehaviorSubject<any>,
    loadingStream: BehaviorSubject<any>,
    filterStream: BehaviorSubject<any>,
  ) {
    this.dataStream = dataStream;
    this.loadingStream = loadingStream;
    this.filterStream = filterStream;
  }
}
