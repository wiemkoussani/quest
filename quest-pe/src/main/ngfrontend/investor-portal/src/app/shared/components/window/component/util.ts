import * as _ from 'lodash';

export class Util {
  public static copy(o: any): any {
    return _.cloneDeep(o);
  }

  public static equal(o1: any, o2: any): boolean {
    return _.isEqual(o1, o2);
  }
}
