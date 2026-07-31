import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CrossFormulaListComponent } from './cross-formula-list.component';

describe('CrossFormulaListComponent', () => {
  let component: CrossFormulaListComponent;
  let fixture: ComponentFixture<CrossFormulaListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CrossFormulaListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CrossFormulaListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
