import { NgModule, Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'abs',
})
export class AbsoluteValuePipe implements PipeTransform {
  transform(value: any, args?: any): any {
    return Math.abs(value);
  }
}

@NgModule({
  declarations: [AbsoluteValuePipe],
  exports: [AbsoluteValuePipe],
})
export class AbsoluteValuePipeModule {}
