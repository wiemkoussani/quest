import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UnlayerConfigurationStepsComponent } from './unlayer-configuration-steps.component';

describe('UnlayerTemplateListComponent', () => {
  let component: UnlayerConfigurationStepsComponent;
  let fixture: ComponentFixture<UnlayerConfigurationStepsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ UnlayerConfigurationStepsComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UnlayerConfigurationStepsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
