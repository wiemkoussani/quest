import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ReducedClassicFinancialSectorComponent } from './reduced-classic-financial-sector.component';

describe('ReducedClassicFinancialSectorComponent', () => {
  let component: ReducedClassicFinancialSectorComponent;
  let fixture: ComponentFixture<ReducedClassicFinancialSectorComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ReducedClassicFinancialSectorComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ReducedClassicFinancialSectorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
