import { PortfolioFilter } from 'models-lib';
import { BehaviorSubject } from 'rxjs';

export class PortfolioService {
  filter: BehaviorSubject<PortfolioFilter> = new BehaviorSubject<PortfolioFilter>(new PortfolioFilter());
}
