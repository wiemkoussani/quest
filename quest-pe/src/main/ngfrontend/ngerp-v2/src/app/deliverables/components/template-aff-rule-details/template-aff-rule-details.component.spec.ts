import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TemplateAffRuleDetailsComponent } from './template-aff-rule-details.component';

describe('TemplateAffRuleDetailsComponent', () => {
  let component: TemplateAffRuleDetailsComponent;
  let fixture: ComponentFixture<TemplateAffRuleDetailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [TemplateAffRuleDetailsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TemplateAffRuleDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
