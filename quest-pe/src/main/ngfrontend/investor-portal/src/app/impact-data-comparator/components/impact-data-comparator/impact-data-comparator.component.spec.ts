import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { ImpactDataComparatorComponent } from './impact-data-comparator.component';

describe('ImpactDataComparatorComponent', () => {
  let component: ImpactDataComparatorComponent;
  let fixture: ComponentFixture<ImpactDataComparatorComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ImpactDataComparatorComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ImpactDataComparatorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
