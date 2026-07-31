import { Inject, Injectable } from '@angular/core';
import { catchError, map } from 'rxjs/operators';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import { finalize, Observable, of, shareReplay } from 'rxjs';
import { UploadServiceInterface } from '../upload-file/interfaces/upload-service.interface';

@Injectable({
  providedIn: 'root',
})
export class ImgUtilsService {
  private imageObservableCache = new Map<number, Observable<SafeUrl>>();

  constructor(
    @Inject('UploadService') private uploadService: UploadServiceInterface,
    private sanitizer: DomSanitizer,
  ) {}

  getSideImageFromService(imageId: any) {
    if (imageId != null) {
      return this.uploadService.downloadFile(imageId).pipe(
        map((image) => {
          if (image) {
            const dataURL = URL.createObjectURL(new Blob([image]));
            return this.sanitizer.bypassSecurityTrustUrl(dataURL);
          }
          return null;
        }),
        catchError((error) => {
          return null;
        }),
      );
    }
  }

  getProfilePictureFromService(imgId: number, reader: FileReader) {
    this.uploadService.downloadFile(imgId).subscribe((image) => {
      if (image) {
        reader.readAsDataURL(image);
      }
    });
  }

  loadImageAndCache(imageId: number, cache: Map<number, SafeUrl>): Observable<SafeUrl> {
    if (imageId != null) {
      const cachedImageUrl = this.getImageFromCache(cache, imageId);
      if (cachedImageUrl) {
        return of(cachedImageUrl);
      }

      const ongoingRequest = this.imageObservableCache.get(imageId);
      if (ongoingRequest) {
        return ongoingRequest;
      }

      const newRequest = this.uploadService.downloadFile(imageId).pipe(
        map((image) => {
          if (image) {
            const dataURL = URL.createObjectURL(new Blob([image]));
            const secureURL = this.sanitizer.bypassSecurityTrustUrl(dataURL);
            this.cacheImage(cache, imageId, secureURL);
            return secureURL;
          }
          return null;
        }),
        catchError(() => of(null)),
        finalize(() => this.imageObservableCache.delete(imageId)),
        shareReplay(1),
      );

      this.imageObservableCache.set(imageId, newRequest);
      return newRequest;
    }
    return of(null);
  }

  cacheImage(cache: Map<number, SafeUrl>, imageId: number, imageUrl: SafeUrl) {
    cache.set(imageId, imageUrl);
  }

  getImageFromCache(cache: Map<number, SafeUrl>, imageId: number): SafeUrl {
    return cache.get(imageId);
  }
}
