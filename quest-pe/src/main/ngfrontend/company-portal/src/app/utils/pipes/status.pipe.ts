import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'status',
})
export class StatusPipe implements PipeTransform {
  transform(value?: string, ...args: any[]): string {
    value = this.replaceAll(value, '_', ' ').toLowerCase();
    return value;
  }

  private replaceAll(string, search, replace): string {
    return string !== undefined && string !== null ? string.split(search).join(replace) : '';
  }
}
