import { Injectable } from '@angular/core';
import { WindowConfig } from '../component/windowConfig';

@Injectable({
  providedIn: 'root',
})
export class WindowConfigService {
  constructor() {}

  createConfig = function (config: WindowConfig, title: string) {
    let titleObj = { title };
    return { ...config, ...titleObj };
  };
}
