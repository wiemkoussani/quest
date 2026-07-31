import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SelectVisibilityRuleComponent } from './select-visibility-rule.component';

describe('SelectVisibilityRuleComponent', () => {
  let component: SelectVisibilityRuleComponent;
  let fixture: ComponentFixture<SelectVisibilityRuleComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [SelectVisibilityRuleComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(SelectVisibilityRuleComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
