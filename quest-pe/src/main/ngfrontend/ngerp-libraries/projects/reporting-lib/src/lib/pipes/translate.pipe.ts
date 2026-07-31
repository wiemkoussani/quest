import { Inject, Optional, Pipe, PipeTransform, NgModule } from '@angular/core';
@Pipe({
  name: 'translate',
})
export class TranslatePipe implements PipeTransform {
  constructor(@Optional() @Inject('TranslatePipe') protected translatePipe: any) {}

  transform(value: string): string {
    return this.translatePipe != null ? this.translatePipe.transform(value) : value;
  }
}

@NgModule({
  declarations: [TranslatePipe],
  exports: [TranslatePipe],
})
export class TranslatePipeModule {}
