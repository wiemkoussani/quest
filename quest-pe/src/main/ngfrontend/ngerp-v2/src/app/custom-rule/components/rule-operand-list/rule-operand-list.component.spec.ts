/* tslint:disable:no-unused-variable */
import { async, ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { DebugElement } from '@angular/core';

import { RuleOperandListComponent } from './rule-operand-list.component';

describe('RuleOperandListComponent', () => {
  let component: RuleOperandListComponent;
  let fixture: ComponentFixture<RuleOperandListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [RuleOperandListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RuleOperandListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
