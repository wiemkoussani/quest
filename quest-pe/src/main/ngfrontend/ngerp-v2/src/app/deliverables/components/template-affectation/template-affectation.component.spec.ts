import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TemplateAffectationComponent } from './template-affectation.component';

describe('TemplateAffectationComponent', () => {
  let component: TemplateAffectationComponent;
  let fixture: ComponentFixture<TemplateAffectationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [TemplateAffectationComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TemplateAffectationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
