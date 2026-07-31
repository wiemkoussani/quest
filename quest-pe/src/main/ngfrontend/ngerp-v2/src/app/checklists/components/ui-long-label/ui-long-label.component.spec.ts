import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { UiLongLabelComponent } from './ui-long-label.component';

describe('UiLongLabelComponent', () => {
  let component: UiLongLabelComponent;
  let fixture: ComponentFixture<UiLongLabelComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [UiLongLabelComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UiLongLabelComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
