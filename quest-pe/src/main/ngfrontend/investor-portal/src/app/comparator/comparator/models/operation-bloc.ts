import { IndicatorBloc } from './indicator-bloc';

export class OperationBloc {
  id: number;
  operation: string;
  firstBloc: IndicatorBloc;
  secondBloc: IndicatorBloc;

  contructor() {
    this.firstBloc = new IndicatorBloc();
    this.secondBloc = new IndicatorBloc();
  }
}
