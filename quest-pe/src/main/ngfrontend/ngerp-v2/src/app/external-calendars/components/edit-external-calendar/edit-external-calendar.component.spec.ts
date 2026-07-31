import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditExternalCalendarComponent } from './edit-external-calendar.component';

describe('EditExternalCalendarComponent', () => {
  let component: EditExternalCalendarComponent;
  let fixture: ComponentFixture<EditExternalCalendarComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ EditExternalCalendarComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EditExternalCalendarComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
