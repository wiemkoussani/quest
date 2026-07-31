import { BehaviorSubject } from 'rxjs';
import { PortfolioFilter } from 'models-lib';
export interface PortfolioServiceInterface {
  filter: BehaviorSubject<PortfolioFilter>;
}
