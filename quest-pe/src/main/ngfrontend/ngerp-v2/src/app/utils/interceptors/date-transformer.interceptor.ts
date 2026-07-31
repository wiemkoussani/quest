import { Injectable } from '@angular/core';
import { HttpEvent, HttpHandler, HttpInterceptor, HttpParams, HttpRequest, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import * as _ from 'lodash';
import { isArray, isBoolean, isNil, isObject } from 'lodash';

@Injectable()
export class DateTransformerInterceptor implements HttpInterceptor {
  static readonly serverTimeZoneUTCOffset: number = 0; //  GMT + serverTimeZoneHour
  constructor() {}

  //function which will be called for all http calls
  intercept(request: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    if (request.body instanceof FormData === false) {
      let reqBody = _.cloneDeep(request.body);
      this.checkDatesInObjectFields(reqBody, 'request');
      let params: HttpParams = request.params;
      params = this.checkDateInParams(params);
      request = request.clone({ params });
      request = request.clone({ body: reqBody });
    }

    return next.handle(request).pipe(
      tap((event) => {
        if (event instanceof HttpResponse) {
          let resBody = event.body;
          this.checkDatesInObjectFields(resBody, 'response');
          event = event.clone({ body: resBody });
        }
        return event;
      }),
    );
  }

  private checkDatesInArrayFields(object, type) {
    object.map((entry) => {
      // if(isArray(entry)){
      //     this.transformNestedDates(entry,type)
      // }else
      if (isObject(entry)) {
        this.checkDatesInObjectFields(entry, type);
      }
      // else
      // if (entry.toUpperCase().includes("DATE") && !isNaN(entry) && type=='response') {
      //     entry = new Date(entry);
      // }else
      // if (entry.toUpperCase().includes("DATE") && (entry instanceof Date) && type=='request') {
      //     entry = entry.getTime();
      // }
    });
  }

  private checkDatesInObjectFields(object, type) {
    for (var i in object) {
      if (isArray(object[i])) {
        this.checkDatesInArrayFields(object[i], type);
      } else if (isObject(object[i]) && !(object[i] instanceof Date)) {
        this.checkDatesInObjectFields(object[i], type);
      } else if (
        i.toUpperCase().includes('DATE') &&
        !(object[i] instanceof Date) &&
        !isNaN(object[i]) &&
        !isNil(object[i]) &&
        !isBoolean(object[i]) &&
        type == 'response'
      ) {
        //Object.assign(object[i],this.fromUTCtoLocale(object[i]));
        //object[i] = new Date(object[i]);
        object[i] = new Date(this.fromUTCtoLocale(object[i]));
        //  console.log(object[i]);
      } else if (i.toUpperCase().includes('DATE') && object[i] instanceof Date && type == 'request') {
        object[i] = this.fromLocaleToUTC(object[i]);
        // console.log(object[i]);
        //object[i] = object[i].getTime();
      }
    }
  }

  private checkDateInParams(params: HttpParams): HttpParams {
    if (params !== null) {
      if (params.has('date')) {
        const dateValue: string | null = params.get('date');
        console.log(dateValue);
        if (dateValue !== null) {
          try {
            const date: Date = new Date(dateValue);

            if (!isNaN(date.getTime())) {
              // Date is valid, update the 'date' parameter
              params = params.set('date', this.fromLocaleToUTC(date).toString());
            } else {
              console.error('Invalid date string:', dateValue);
            }
          } catch (error) {
            console.error('Error parsing date string:', dateValue, error);
          }
        }
      }
    }

    return params;
  }
  private fromLocaleToUTC(date: Date): number {
    //return new Date(timestamp).getTime() - (new Date(timestamp).getTimezoneOffset()*60*1000 );
    return Date.UTC(date.getFullYear(), date.getMonth(), date.getDate(), date.getHours(), 0, 0, 0);
    //return Date.UTC(date.getUTCFullYear(), date.getUTCMonth(),date.getUTCDate(), date.getUTCHours(),date.getUTCMinutes(), date.getUTCSeconds(),date.getUTCMilliseconds());
  }

  private fromUTCtoLocale(timestamp: number): Date {
    return new Date(timestamp + new Date(timestamp).getTimezoneOffset() * 60 * 1000);
    //return new Date(timestamp);
  }
}
