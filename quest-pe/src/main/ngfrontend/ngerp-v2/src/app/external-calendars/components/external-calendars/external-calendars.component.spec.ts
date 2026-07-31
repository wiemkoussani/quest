import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ExternalCalendarsComponent } from './external-calendars.component';

describe('ExternalCalendarsComponent', () => {
  let component: ExternalCalendarsComponent;
  let fixture: ComponentFixture<ExternalCalendarsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ ExternalCalendarsComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ExternalCalendarsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
