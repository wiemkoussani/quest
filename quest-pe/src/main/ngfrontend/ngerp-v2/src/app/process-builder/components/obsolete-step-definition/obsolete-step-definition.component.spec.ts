import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ObsoleteStepDefinitionComponent } from './obsolete-step-definition.component';

describe('ObsoleteStepDefinitionComponent', () => {
  let component: ObsoleteStepDefinitionComponent;
  let fixture: ComponentFixture<ObsoleteStepDefinitionComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ObsoleteStepDefinitionComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ObsoleteStepDefinitionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
