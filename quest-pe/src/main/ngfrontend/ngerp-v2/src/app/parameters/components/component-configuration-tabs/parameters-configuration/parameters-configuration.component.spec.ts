import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ParametersConfigurationComponent } from './parameters-configuration.component';

describe('ParametersConfigurationComponent', () => {
  let component: ParametersConfigurationComponent;
  let fixture: ComponentFixture<ParametersConfigurationComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ParametersConfigurationComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ParametersConfigurationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
