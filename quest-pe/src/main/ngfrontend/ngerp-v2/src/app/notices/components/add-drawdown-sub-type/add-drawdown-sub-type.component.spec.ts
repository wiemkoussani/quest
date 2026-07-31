import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddDrawdownSubTypeComponent } from './add-drawdown-sub-type.component';

describe('AddDrawdownSubTypeComponent', () => {
  let component: AddDrawdownSubTypeComponent;
  let fixture: ComponentFixture<AddDrawdownSubTypeComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddDrawdownSubTypeComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddDrawdownSubTypeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
