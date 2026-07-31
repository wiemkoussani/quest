import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { CompaniesSelectionComponent } from './companies-selection.component';

describe('CompaniesSelectionComponent', () => {
  let component: CompaniesSelectionComponent;
  let fixture: ComponentFixture<CompaniesSelectionComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [CompaniesSelectionComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CompaniesSelectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
