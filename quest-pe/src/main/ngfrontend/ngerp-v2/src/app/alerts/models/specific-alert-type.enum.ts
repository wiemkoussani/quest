export enum SpecificAlertTypeEnum {
  MANUAL = 'MANUAL',
}

export namespace SpecificAlertTypeEnum {
  export function toString(type: SpecificAlertTypeEnum): string {
    switch (type) {
      case SpecificAlertTypeEnum.MANUAL:
        return 'Manual';
      default:
        return 'Unknown Task';
    }
  }
}
