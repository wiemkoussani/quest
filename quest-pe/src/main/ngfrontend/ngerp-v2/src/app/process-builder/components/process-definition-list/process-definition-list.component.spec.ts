import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ProcessDefinitionListComponent } from './process-definition-list.component';

describe('ProcessDefinitionListComponent', () => {
  let component: ProcessDefinitionListComponent;
  let fixture: ComponentFixture<ProcessDefinitionListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessDefinitionListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessDefinitionListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
