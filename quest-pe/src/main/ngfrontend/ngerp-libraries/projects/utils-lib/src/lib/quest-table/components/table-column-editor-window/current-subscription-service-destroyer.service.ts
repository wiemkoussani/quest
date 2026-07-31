import { Injectable } from '@angular/core';
import { ReplaySubject } from 'rxjs';

@Injectable()
/**
 *
 *      the destroySubject is used to destroy the subscriptions
 *      * how to use it
 *
 *      *  inject the service into your component:
 *
 *      * constructor(private destroyer:CurrentSubscriptionServiceDestroyer)
 *
 *      * add to your observable : .pipe(takeUntil(destroyer.destroySubject))
 *
 *      * in the destroy method :  ngOnDestroy(){
 *           this.destroyer.cleanSubscription()
 *      }
 *
 */
export class CurrentSubscriptionServiceDestroyer {
  destroySubject: ReplaySubject<boolean> = new ReplaySubject(1);
  cleanSubscription() {
    this.destroySubject.next(true);
    this.destroySubject.complete();
  }
}
