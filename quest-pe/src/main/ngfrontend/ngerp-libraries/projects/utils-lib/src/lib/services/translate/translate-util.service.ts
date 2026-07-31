import { Inject, Injectable } from '@angular/core';
import { from, iif, Observable, of } from 'rxjs';
import { map, switchMap, tap } from 'rxjs/operators';
import { TranslateService } from '@ngx-translate/core';

@Injectable({
  providedIn: 'root',
})
export class TranslateUtilService {
  constructor(@Inject('TranslateService') private translateService: TranslateService) {}

  public safeTranslate(toTranslate: string): Observable<string>;

  /**
   * @param toTranslate this is should be the key or any valid string
   * safe translate
   *  the key will be translated if and only if the translation service return a valid string
   */
  public safeTranslate(toTranslate: string): Observable<string[] | string> {
    let stringOrArray$ = of(toTranslate);

    return stringOrArray$.pipe(
      switchMap((name) => (name ? this.translateService.get(name) : of(''))),
      map((result) => (typeof result === 'string' ? result : toTranslate)),
    );
  }
}
