import { IndicatorBloc } from './indicator-bloc';
import { OperationBloc } from './operation-bloc';

export class PortalComparatorBloc {
  id: number;
  indicatorBloc: IndicatorBloc;
  operationBloc: OperationBloc;

  constructor() {
    this.indicatorBloc = new IndicatorBloc();
    this.operationBloc = new OperationBloc();
  }
}
