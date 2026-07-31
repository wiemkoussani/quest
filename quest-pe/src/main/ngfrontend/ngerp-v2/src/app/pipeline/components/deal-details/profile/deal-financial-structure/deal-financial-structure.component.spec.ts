import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DealFinancialStructureComponent } from './deal-financial-structure.component';

describe('DealFinancialStructureComponent', () => {
  let component: DealFinancialStructureComponent;
  let fixture: ComponentFixture<DealFinancialStructureComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DealFinancialStructureComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DealFinancialStructureComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
