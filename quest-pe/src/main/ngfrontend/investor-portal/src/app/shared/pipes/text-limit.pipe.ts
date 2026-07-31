import { Pipe, PipeTransform, NgModule } from '@angular/core';

@Pipe({
  name: 'limitTo',
})
export class TextLimitPipe implements PipeTransform {
  transform(value: string, args: string): string {
    // let limit = args.length > 0 ? parseInt(args[0], 10) : 10;
    // let trail = args.length > 1 ? args[1] : '...';
    if (value != undefined) {
      let limit = args ? parseInt(args, 10) : 10;
      let trail = '...';

      return value.length > limit ? value.substring(0, limit) + trail : value;
    }
    return null;
  }
}

@NgModule({
  declarations: [TextLimitPipe],
  exports: [TextLimitPipe],
})
export class TextLimitPipeModule {}
