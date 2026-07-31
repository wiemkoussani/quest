import { BehaviorSubject } from 'rxjs';
import { DealFilter } from 'models-lib';
export interface DealServiceInterface {
  filter: BehaviorSubject<DealFilter | null>;
}
