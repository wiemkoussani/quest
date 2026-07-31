import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddDrawdownComponent } from './add-drawdown.component';

describe('AddDrawdownComponent', () => {
  let component: AddDrawdownComponent;
  let fixture: ComponentFixture<AddDrawdownComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddDrawdownComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddDrawdownComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
