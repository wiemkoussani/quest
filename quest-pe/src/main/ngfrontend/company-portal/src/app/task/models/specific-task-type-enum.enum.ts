export enum SpecificTaskTypeEnum {
  DELIVERABLE_TASK_INSTANCE = 'DELIVERABLE_TASK_INSTANCE',
}

export namespace SpecificTaskTypeEnum {
  export function toString(type: SpecificTaskTypeEnum): string {
    switch (type) {
      case SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE:
        return 'Deliverable Task Validation';
      default:
        return 'Unknown Task';
    }
  }
}
