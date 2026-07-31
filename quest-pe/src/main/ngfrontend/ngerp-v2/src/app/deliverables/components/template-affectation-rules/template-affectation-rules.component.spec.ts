import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TemplateAffectationRulesComponent } from './template-affectation-rules.component';

describe('TemplateAffectationRulesComponent', () => {
  let component: TemplateAffectationRulesComponent;
  let fixture: ComponentFixture<TemplateAffectationRulesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [TemplateAffectationRulesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TemplateAffectationRulesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
