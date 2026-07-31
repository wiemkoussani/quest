import {
  Directive,
  ComponentFactoryResolver,
  ViewContainerRef,
  NgModule,
  Output,
  EventEmitter,
  Input,
} from '@angular/core';
import { ImageCropResizeComponent } from '../components/image-crop-resize/image-crop-resize.component';

@Directive({
  selector: '[image-crop-resize]',
})
export class ImageCropResizeDirective {
  @Output() modifiedImage: EventEmitter<any> = new EventEmitter();
  cropComponent: ImageCropResizeComponent;

  constructor(private container: ViewContainerRef, private cfr: ComponentFactoryResolver) {
    this.createImageCropComponent();
  }

  @Input() set image(_image) {
    this.cropComponent.croppedImage = _image;
    this.cropComponent.images = [{ source: _image, thumbnail: _image, title: 'Picture' }];
  }

  @Input() set imageType(_name) {
    this.cropComponent.imageType = _name;
  }

  @Input() set isReadOnly(_isReadOnly) {
    this.cropComponent.isReadOnly = _isReadOnly;
  }

  createImageCropComponent() {
    const uploadFactory = this.cfr.resolveComponentFactory(ImageCropResizeComponent);
    const uploadComponentRef = this.container.createComponent(uploadFactory);
    this.cropComponent = uploadComponentRef.instance;
    this.cropComponent.imageReadyEvent.subscribe((imageObj) => {
      this.modifiedImage.emit(imageObj);
    });
  }
}
