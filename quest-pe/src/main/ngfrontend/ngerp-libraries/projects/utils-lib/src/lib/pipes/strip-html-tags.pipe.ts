import { Pipe, PipeTransform, NgModule } from '@angular/core';
@Pipe({
  name: 'stripHTML',
})
export class StripHtmlPipe implements PipeTransform {
  transform(value: string, separator?: string): string {
    let result: any = value.replace(/<.*?>/g, ''); // replace tags
    if (separator != null) {
      result = result.match(/.{1,11}/g) || [];
      result = result.join(separator);
    }

    return result;
  }
}

@NgModule({
  declarations: [StripHtmlPipe],
  exports: [StripHtmlPipe],
})
export class StripHtmlPipeModule {}
