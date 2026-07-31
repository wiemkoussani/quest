import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { EventsDialogComponent } from './events-dialog.component';

describe('EventsDialogComponent', () => {
  let component: EventsDialogComponent;
  let fixture: ComponentFixture<EventsDialogComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [EventsDialogComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EventsDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
