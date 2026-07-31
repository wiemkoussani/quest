import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MicrosoftCalendarsComponent } from './microsoft-calendars.component';

describe('MicrosoftCalendarsComponent', () => {
  let component: MicrosoftCalendarsComponent;
  let fixture: ComponentFixture<MicrosoftCalendarsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ MicrosoftCalendarsComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MicrosoftCalendarsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
