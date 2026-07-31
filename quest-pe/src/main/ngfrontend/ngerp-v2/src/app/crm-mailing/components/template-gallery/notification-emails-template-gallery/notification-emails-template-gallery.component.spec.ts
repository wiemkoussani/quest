import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NotificationEmailsTemplateGalleryComponent } from './notification-emails-template-gallery.component';

describe('NotificationEmailsTemplateGalleryComponent', () => {
  let component: NotificationEmailsTemplateGalleryComponent;
  let fixture: ComponentFixture<NotificationEmailsTemplateGalleryComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ NotificationEmailsTemplateGalleryComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(NotificationEmailsTemplateGalleryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
