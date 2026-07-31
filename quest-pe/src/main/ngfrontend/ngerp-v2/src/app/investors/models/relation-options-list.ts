import { Observable } from 'rxjs';

export class RelationOptionsList {
  fundNamesList: any[] = [];
  rolesList: any[] = [];
  typesList: any[] = [];
  nameOptionsService: (word: string) => Observable<any>;
}
