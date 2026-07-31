import { Injectable } from '@angular/core';
import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { isArray, isBoolean, isNil, isObject } from 'lodash';
import { NumberFormatPipe } from 'utils-lib';

@Injectable()
export class ReportingAmountFormatInterceptor implements HttpInterceptor {
  fieldsToFormat: string[] = ['amount', 'high', 'low'];
  constructor(private numberFormatPipe: NumberFormatPipe) {}
  intercept(request: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    return next.handle(request).pipe(
      tap((event) => {
        if (
          event instanceof HttpResponse &&
          (request.url.includes('/reporting/') ||
            request.url.includes('/fund-raising-reporting') ||
            request.url.includes('/cashflows-reporting'))
        ) {
          let resBody = event.body;
          this.checkAmountInObjectFields(resBody);
          event = event.clone({ body: resBody });
        }
        return event;
      }),
    );
  }

  private checkAmountInArrayFields(object) {
    object.map((entry) => {
      if (isObject(entry)) {
        this.checkAmountInObjectFields(entry);
      }
    });
  }

  private checkAmountInObjectFields(object) {
    for (var i in object) {
      if (isArray(object[i])) {
        this.checkAmountInArrayFields(object[i]);
      }
      if (isObject(object[i])) {
        this.checkAmountInObjectFields(object[i]);
      }
      if (
        this.fieldsToFormat.includes(i.toLowerCase()) &&
        !isNaN(object[i]) &&
        !isNil(object[i]) &&
        !isBoolean(object[i])
      ) {
        object[`${i.toLowerCase()}Formatted`] = this.numberFormatPipe.transform(object[i]);
      }
    }
  }
}
