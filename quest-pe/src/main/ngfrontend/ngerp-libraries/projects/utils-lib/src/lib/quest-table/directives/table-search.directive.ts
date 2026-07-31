import { Directive, ElementRef, Host, OnDestroy, Optional } from '@angular/core';
import { fromEvent, Subscription } from 'rxjs';
import { debounceTime, distinctUntilChanged, map, switchMap, tap } from 'rxjs/operators';
import { TableDirective } from './table.directive';
@Directive({
  selector: '[tableSearch]',
})
export class TableSearchDirective implements OnDestroy {
  searchSub: Subscription = fromEvent(this.element, 'keyup')
    .pipe(
      debounceTime(500),
      map((event: Event) => (<HTMLInputElement>event.target).value),
      distinctUntilChanged(),
      tap((searchTerm) => (this.tableDirective.searchTerm = searchTerm)),
    )
    .subscribe((_) => this.tableDirective.reloadTable());

  constructor(private host: ElementRef<HTMLInputElement>, @Optional() @Host() private tableDirective: TableDirective) {}

  get element() {
    return this.host.nativeElement;
  }

  ngOnDestroy(): void {
    this.searchSub.unsubscribe();
  }
}
