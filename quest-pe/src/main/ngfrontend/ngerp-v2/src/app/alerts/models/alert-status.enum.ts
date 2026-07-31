export enum AlertStatusEnum {
  SEEN = 'SEEN',
  UNSEEN = 'UNSEEN',
  DISCARDED = 'DISCARDED',
}

export namespace AlertStatusEnum {
  export function toOpposite(status: AlertStatusEnum): AlertStatusEnum {
    switch (status) {
      case AlertStatusEnum.SEEN:
        return AlertStatusEnum.UNSEEN;
      case AlertStatusEnum.UNSEEN:
        return AlertStatusEnum.SEEN;
      default:
        return AlertStatusEnum.SEEN;
    }
  }
}
