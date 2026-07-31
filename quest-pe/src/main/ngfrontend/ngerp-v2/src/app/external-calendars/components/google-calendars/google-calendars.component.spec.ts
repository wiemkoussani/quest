import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GoogleCalendarsComponent } from './google-calendars.component';

describe('GoogleCalendarsComponent', () => {
  let component: GoogleCalendarsComponent;
  let fixture: ComponentFixture<GoogleCalendarsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ GoogleCalendarsComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GoogleCalendarsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
