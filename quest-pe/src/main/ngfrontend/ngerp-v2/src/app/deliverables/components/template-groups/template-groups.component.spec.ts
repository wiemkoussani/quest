import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TemplateGroupsComponent } from './template-groups.component';

describe('TemplateGroupsComponent', () => {
  let component: TemplateGroupsComponent;
  let fixture: ComponentFixture<TemplateGroupsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [TemplateGroupsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TemplateGroupsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
