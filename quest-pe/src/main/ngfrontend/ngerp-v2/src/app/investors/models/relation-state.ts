export class RelationState {
  submitted: boolean = false;
  touchedName: boolean;
  touchedRole: boolean;
  touchedType: boolean;
  touchedFund: boolean;
  disabledFundName: boolean = true;
  requiredDescription: boolean = true;
  disabledType: boolean;
}
