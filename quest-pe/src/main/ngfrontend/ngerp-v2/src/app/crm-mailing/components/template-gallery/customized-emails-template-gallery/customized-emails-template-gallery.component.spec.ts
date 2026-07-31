import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CustomizedEmailsTemplateGalleryComponent } from './customized-emails-template-gallery.component';

describe('CustomizedEmailsTemplateGalleryComponent', () => {
  let component: CustomizedEmailsTemplateGalleryComponent;
  let fixture: ComponentFixture<CustomizedEmailsTemplateGalleryComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ CustomizedEmailsTemplateGalleryComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CustomizedEmailsTemplateGalleryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
