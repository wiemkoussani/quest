import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DecimalEditWindowComponent } from './decimal-edit-window.component';

describe('DecimalEditWindowComponent', () => {
  let component: DecimalEditWindowComponent;
  let fixture: ComponentFixture<DecimalEditWindowComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DecimalEditWindowComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DecimalEditWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
