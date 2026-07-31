import { NgModule, Pipe, PipeTransform } from '@angular/core';
@Pipe({
  name: 'highlighter',
})
export class HighlighterPipe implements PipeTransform {
  transform(value: any, args: any, isLink: boolean, type: string): unknown {
    if (!args) return value;
    if (isLink) {
      const oldValue = value;
      let result: any = value.replace(/<.*?>/g, '');
      const re = new RegExp(args, 'igm');
      value = result.replace(re, '<span class="highlighted-text">$&</span>');
      value = `<a>${value} </a>`;
    } else {
      if (type === 'full') {
        let result: any = value.replace(/<.*?>/g, '');
        const re = new RegExp(`\\b(${args}\\b)`, 'igm');
        value = result.replace(re, '<span class="highlighted-text">$1</span>');
      } else {
        let result: any = value.replace(/<.*?>/g, '');
        const re = new RegExp(args, 'igm');
        value = result.replace(re, '<span class="highlighted-text">$&</span>');
      }
    }

    return value;
  }
}
@NgModule({
  declarations: [HighlighterPipe],
  exports: [HighlighterPipe],
})
export class HighlightePipeModule {}
