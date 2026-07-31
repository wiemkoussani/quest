export enum GenericAlertTypeEnum {
  ALERT = 'ALERT',
  RECEIVABLE = 'RECEIVABLE',
  AFRICINVEST_RULE_ALERT = 'AFRICINVEST_RULE_ALERT',
  DEAL_RULE_ALERT = 'DEAL_RULE_ALERT',
  SUBFUND_RULE_ALERT = 'SUBFUND_RULE_ALERT',
}

export namespace GenericAlertTypeEnum {
  export function toString(type: GenericAlertTypeEnum): string {
    switch (type) {
      case GenericAlertTypeEnum.RECEIVABLE:
        return 'Receivable';
      case GenericAlertTypeEnum.ALERT:
        return 'Reminder';
      case GenericAlertTypeEnum.AFRICINVEST_RULE_ALERT:
        return 'Alert';
      case GenericAlertTypeEnum.DEAL_RULE_ALERT:
        return 'Alert';
      case GenericAlertTypeEnum.SUBFUND_RULE_ALERT:
        return 'Alert';
      default:
        return 'Unknown Task';
    }
  }
}
