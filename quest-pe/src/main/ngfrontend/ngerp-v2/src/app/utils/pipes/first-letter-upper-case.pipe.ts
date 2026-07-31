import { Pipe, PipeTransform, NgModule } from '@angular/core';
import { isNil } from 'lodash';

@Pipe({
  name: 'firstLetterUppercase',
})
export class FirstLetterUppercasePipe implements PipeTransform {
  transform(input: string, concatenationOperator?: string): any {
    let result: string = '';
    if (isNil(input)) {
      return input;
    }
    if (concatenationOperator == undefined) {
      concatenationOperator = ' ';
    }
    input.split(' ').map((str) => {
      str = str.charAt(0).toUpperCase() + str.substring(1, str.length).toLowerCase();
      result = result.concat(str, concatenationOperator);
    });
    result = result.substr(0, result.length - 1);
    if (input.toLocaleLowerCase() === "cote d'ivoire") result = "Cote_d'Ivoire";
    return result;
  }
}

@NgModule({
  declarations: [FirstLetterUppercasePipe],
  exports: [FirstLetterUppercasePipe],
})
export class FirstLetterUppercasePipeModule {}
