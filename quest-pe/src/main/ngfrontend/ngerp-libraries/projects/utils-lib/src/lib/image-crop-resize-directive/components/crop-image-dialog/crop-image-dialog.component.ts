import { Component, OnInit, Inject } from '@angular/core';
import { ImageTransform, ImageCroppedEvent, Dimensions, ImageCropperComponent } from 'ngx-image-cropper';
import * as ImageCropper from 'ngx-image-cropper';
import { Window } from 'window-lib';
import { HttpResponse } from '@angular/common/http';
import { UploadServiceInterface } from '../../../search-auto-complete/interfaces/upload-service-interface';
import { PanelModule } from 'primeng/panel';
import { ButtonModule } from 'primeng/button';

@Component({
  selector: 'app-image-crop-resize-directive',
  templateUrl: './crop-image-dialog.component.html',
  styleUrls: ['./crop-image-dialog.component.css'],
  standalone: true,
  imports: [ImageCropperComponent, PanelModule, ButtonModule],
})
export class CropImageDialogComponent extends Window implements OnInit {
  imageChangedEvent: any = '';
  croppedImage: any = '';
  canvasRotation = 0;
  rotation = 0;
  scale = 1;
  showCropper = false;
  containWithinAspectRatio = false;
  transform: ImageTransform = {};

  constructor(@Inject('UploadService') private uploadService: UploadServiceInterface) {
    super();
  }

  ngOnInit() {
    this.imageChangedEvent = this.data.changeEvent;
    this.getImageFromService(this.data.documentId);
  }

  getImageFromService(imgId: number) {
    this.uploadService.downloadFile(imgId).subscribe(
      (data) => {
        this.createImageFromBlob(data);
      },
      (error) => {},
    );
  }
  createImageFromBlob(image: Blob) {
    let reader = new FileReader();
    reader.addEventListener(
      'load',
      (event) => {
        this.croppedImage = reader.result;
        this.imageLoaded();
      },
      false,
    );

    if (image) {
      reader.readAsDataURL(image);
    }
  }

  fileChangeEvent(event: any): void {
    console.log(event);
    this.imageChangedEvent = event;
  }

  imageCropped(event: ImageCroppedEvent) {
    if (!event.base64) {
      return;
    }
    this.croppedImage = event.base64;
    // console.log(event, ImageCropper.base64ToFile(event.base64));
  }

  imageLoaded() {
    this.showCropper = true;
    console.log('Image loaded');
  }

  cropperReady(sourceImageDimensions: Dimensions) {
    console.log('Cropper ready', sourceImageDimensions);
  }

  loadImageFailed() {
    console.log('Load failed');
  }

  rotateLeft() {
    this.canvasRotation--;
    this.flipAfterRotate();
  }

  rotateRight() {
    this.canvasRotation++;
    this.flipAfterRotate();
  }

  private flipAfterRotate() {
    const flippedH = this.transform.flipH;
    const flippedV = this.transform.flipV;
    this.transform = {
      ...this.transform,
      flipH: flippedV,
      flipV: flippedH,
    };
  }

  flipHorizontal() {
    this.transform = {
      ...this.transform,
      flipH: !this.transform.flipH,
    };
  }

  flipVertical() {
    this.transform = {
      ...this.transform,
      flipV: !this.transform.flipV,
    };
  }

  resetImage() {
    this.scale = 1;
    this.rotation = 0;
    this.canvasRotation = 0;
    this.transform = {};
  }

  zoomOut() {
    this.scale -= 0.1;
    this.transform = {
      ...this.transform,
      scale: this.scale,
    };
  }

  zoomIn() {
    this.scale += 0.1;
    this.transform = {
      ...this.transform,
      scale: this.scale,
    };
  }

  toggleContainWithinAspectRatio() {
    this.containWithinAspectRatio = !this.containWithinAspectRatio;
  }

  updateRotation() {
    this.transform = {
      ...this.transform,
      rotate: this.rotation,
    };
  }

  close() {
    this.closeEvent.emit();
  }

  saveCroppedImage() {
    fetch(this.croppedImage)
      .then((res) => res.blob())
      .then((blob) => {
        const file = new File([blob], `${this.data.title}.png`, { type: 'image/png' });
        this.uploadService.uploadFile(file).subscribe((res) => {
          if (res instanceof HttpResponse) {
            var results = { croppedImage: this.croppedImage, imageDto: res.body };
            this.dataChangeEvent.emit(results);
            this.closeEvent.emit();
          }
        });
      });
  }
}
