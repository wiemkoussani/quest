import { Util } from 'window-lib';

export class MapUtil {
  public static hasKey(map: Map<any, any>, key: any): boolean {
    let mapKey: any;
    const keys = map.keys();
    if (map.size != 0) {
      while ((mapKey = keys.next().value)) {
        if (Util.equal(mapKey, key)) {
          return true;
        }
      }
    }
    return false;
  }

  public static getKey(map: Map<any, any>, key: any): any {
    let mapKey: any;
    const keys = map.keys();
    if (map.size != 0) {
      while ((mapKey = keys.next().value)) {
        if (Util.equal(mapKey, key)) {
          return mapKey;
        }
      }
    }
    return null;
  }

  public static getValueByKey(map: Map<any, any>, key: any): any {
    let mapKey: any;
    const keys = map.keys();
    while ((mapKey = keys.next().value)) {
      if (Util.equal(mapKey, key)) {
        return map.get(mapKey);
      }
    }
  }

  public static mapToObj(inputMap: Map<any, any>) {
    let obj = {};
    inputMap.forEach((value, key) => (obj[key] = value));
    return obj;
  }

  public static arrayMapToArrayObj(mapList: Map<any, any>[]) {
    let result = [];
    console.log('mapList');
    console.log(mapList);
    mapList.forEach((elem) => result.push(this.mapToObj(elem)));
    return result;
  }
}
