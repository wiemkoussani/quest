export class AfricinvestEntity {
  id: number;
  name: string = '';
  subType: string;
  type: string;
  parentGroup: AfricinvestEntity;
  extraDetails: any;
  category: any;
  constructor() {}
}
