export enum AlertStateEnum {
  READ = 'READ',
  UNREAD = 'UNREAD',
  ALL = 'ALL',
}

export namespace AlertStateEnum {
  export function toOpposite(state: AlertStateEnum): AlertStateEnum {
    switch (state) {
      case AlertStateEnum.READ:
        return AlertStateEnum.UNREAD;
      case AlertStateEnum.UNREAD:
        return AlertStateEnum.READ;
      default:
        return AlertStateEnum.READ;
    }
  }
}
