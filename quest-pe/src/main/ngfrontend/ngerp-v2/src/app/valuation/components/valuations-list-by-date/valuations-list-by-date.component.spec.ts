import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ValuationsListByDateComponent } from './valuations-list-by-date.component';

describe('ValuationsListByDateComponent', () => {
  let component: ValuationsListByDateComponent;
  let fixture: ComponentFixture<ValuationsListByDateComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ValuationsListByDateComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ValuationsListByDateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
