import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GenerateExternalLinkComponent } from './generate-external-link.component';

describe('GenerateExternalLinkComponent', () => {
  let component: GenerateExternalLinkComponent;
  let fixture: ComponentFixture<GenerateExternalLinkComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ GenerateExternalLinkComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GenerateExternalLinkComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
