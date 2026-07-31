import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'toDate', pure: true })
export class ToDatePipe implements PipeTransform {
  transform(value: string | null | undefined): Date | null {
    return value ? new Date(value) : null;
  }
}
