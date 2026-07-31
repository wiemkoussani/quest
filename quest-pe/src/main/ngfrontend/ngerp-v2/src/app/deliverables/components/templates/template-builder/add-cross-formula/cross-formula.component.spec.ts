import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CrossFormulaComponent } from './cross-formula.component';

describe('CrossFormulaComponent', () => {
  let component: CrossFormulaComponent;
  let fixture: ComponentFixture<CrossFormulaComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CrossFormulaComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CrossFormulaComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
