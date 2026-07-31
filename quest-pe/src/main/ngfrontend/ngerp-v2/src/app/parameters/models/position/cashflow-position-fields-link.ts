import { PositionLinkTypeEnum } from '../../../investment-cashflows/models/PositionLinkType.enum';
import { PositionFormulaEnum } from '../../../investment-cashflows/models/PositionFormula.enum';

export class CashflowPositionFieldsLink {
  id: number;
  cashflowField: any;
  positionField: any;
  positionLinkTypeEnum: PositionLinkTypeEnum;
  positionFormulaEnum: PositionFormulaEnum;

  constructor() {
    this.id = null;
    this.cashflowField = null;
    this.positionField = null;
    this.positionLinkTypeEnum = null;
    this.positionFormulaEnum = null;
  }
}
