import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UnlayerTemplateImportStepsComponent } from './unlayer-template-import-steps.component';

describe('UnlayerTemplateImportStepsComponent', () => {
  let component: UnlayerTemplateImportStepsComponent;
  let fixture: ComponentFixture<UnlayerTemplateImportStepsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ UnlayerTemplateImportStepsComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UnlayerTemplateImportStepsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
