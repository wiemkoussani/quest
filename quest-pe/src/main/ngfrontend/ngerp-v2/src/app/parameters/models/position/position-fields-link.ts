import { PositionFormulaEnum } from '../../../investment-cashflows/models/PositionFormula.enum';
import { PositionLinkTypeEnum } from '../../../investment-cashflows/models/PositionLinkType.enum';

export class PositionFieldLink {
  cashflowLinkId: number;
  positionField: any;
  positionLinkTypeEnum: PositionLinkTypeEnum;
  positionFormulaEnum: PositionFormulaEnum;

  constructor() {
    this.cashflowLinkId = null;
    this.positionField = null;
    this.positionLinkTypeEnum = null;
    this.positionFormulaEnum = null;
  }
}
