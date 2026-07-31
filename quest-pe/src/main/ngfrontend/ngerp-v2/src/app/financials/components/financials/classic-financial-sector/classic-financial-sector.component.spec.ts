import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ClassicFinancialSectorComponent } from './classic-financial-sector.component';

describe('ClassicFinancialSectorComponent', () => {
  let component: ClassicFinancialSectorComponent;
  let fixture: ComponentFixture<ClassicFinancialSectorComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ClassicFinancialSectorComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ClassicFinancialSectorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
