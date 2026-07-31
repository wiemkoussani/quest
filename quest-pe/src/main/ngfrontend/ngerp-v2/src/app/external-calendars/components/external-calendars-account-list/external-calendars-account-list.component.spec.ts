import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ExternalCalendarsAccountListComponent } from './external-calendars-account-list.component';

describe('ExternalCalendarsAccountListComponent', () => {
  let component: ExternalCalendarsAccountListComponent;
  let fixture: ComponentFixture<ExternalCalendarsAccountListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ ExternalCalendarsAccountListComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ExternalCalendarsAccountListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
