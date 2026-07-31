import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DefaultTemplateAffectationComponent } from './default-template-affectation.component';

describe('DefaultTemplateAffectationComponent', () => {
  let component: DefaultTemplateAffectationComponent;
  let fixture: ComponentFixture<DefaultTemplateAffectationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DefaultTemplateAffectationComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DefaultTemplateAffectationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
