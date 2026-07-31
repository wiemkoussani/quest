import * as _ from 'lodash';

export class Util {
  public static copy(o: any): any {
    return _.cloneDeep(o);
  }

  public static equal(o1: any, o2: any): boolean {
    return _.isEqual(o1, o2);
  }

  public static extendAndOmitUndefined(source: any, overrides: any): any {
    return _.chain(source).extend(overrides).omitBy(_.isUndefined).value();
  }

  public static getValue(object: any, path: any): any {
    return _.get(object, path);
  }
}
