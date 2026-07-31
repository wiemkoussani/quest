import { Shareholder } from './shareholder';

export class CompanyShareholders {
  shareholder: Shareholder;
  shareholdersToDelete: number[];
  constructor() {
    this.shareholdersToDelete = [];
  }
}
