import { TransitionItem } from './transition-item';
import { StatusGroup } from './status-group';

export class TransitionSnapshot {
  id: number;
  creationDate: Date;
  statusGroup: StatusGroup;
  transitionItemList: TransitionItem[];
  constructor() {
    this.id = null;
    this.transitionItemList = [];
    this.statusGroup = new StatusGroup();
  }
}
