import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UnlayerTemplateGalleryComponent } from './unlayer-template-gallery.component';

describe('UnlayerTemplateGalleryComponent', () => {
  let component: UnlayerTemplateGalleryComponent;
  let fixture: ComponentFixture<UnlayerTemplateGalleryComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ UnlayerTemplateGalleryComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UnlayerTemplateGalleryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
