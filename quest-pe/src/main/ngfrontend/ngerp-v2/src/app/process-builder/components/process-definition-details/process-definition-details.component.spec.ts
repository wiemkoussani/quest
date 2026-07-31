import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ProcessDefinitionDetailsComponent } from './process-definition-details.component';

describe('ProcessDefinitionDetailsComponent', () => {
  let component: ProcessDefinitionDetailsComponent;
  let fixture: ComponentFixture<ProcessDefinitionDetailsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessDefinitionDetailsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessDefinitionDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
