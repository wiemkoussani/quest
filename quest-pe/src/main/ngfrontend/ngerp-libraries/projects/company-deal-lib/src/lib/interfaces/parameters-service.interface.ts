import { Observable } from 'rxjs';

export interface ParametersServiceInterface {
  getCoInvestmentParameters(): Observable<any>;
}
