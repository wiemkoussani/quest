import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DateEditWindowComponent } from './date-edit-window.component';

describe('DateEditWindowComponent', () => {
  let component: DateEditWindowComponent;
  let fixture: ComponentFixture<DateEditWindowComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DateEditWindowComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DateEditWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
