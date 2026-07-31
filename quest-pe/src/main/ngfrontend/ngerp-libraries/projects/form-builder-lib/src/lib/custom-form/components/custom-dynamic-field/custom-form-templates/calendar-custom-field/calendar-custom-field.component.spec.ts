import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CalendarCustomFieldComponent } from './calendar-custom-field.component';

describe('CalendarCustomFieldComponent', () => {
  let component: CalendarCustomFieldComponent;
  let fixture: ComponentFixture<CalendarCustomFieldComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CalendarCustomFieldComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CalendarCustomFieldComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
