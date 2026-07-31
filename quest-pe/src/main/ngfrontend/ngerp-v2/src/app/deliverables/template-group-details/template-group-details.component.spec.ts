import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TemplateGroupDetailsComponent } from './template-group-details.component';

describe('TemplateGroupDetailsComponent', () => {
  let component: TemplateGroupDetailsComponent;
  let fixture: ComponentFixture<TemplateGroupDetailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [TemplateGroupDetailsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TemplateGroupDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
