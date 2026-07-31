import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { Post } from '../models/post';

@Injectable({
  providedIn: 'root',
})
export class PostService extends BaseHttpService {
  private uri = `${this.baseResourceURI}/forum/posts`;
  constructor(private httpClient: HttpClient) {
    super('');
  }

  getAllPosts(): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(this.uri, options);
  }

  getUsers = (): Observable<any> => {
    let uri = `${this.baseResourceURI}/users`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  removePost = (postId: number): Observable<any> => {
    let uri = `${this.uri}/${postId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<any>(uri, options);
  };

  getPostByCommentId(idComment: number): Observable<any> {
    let uri = `${this.uri}/${idComment}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }

  getPostById(id: number): Observable<any> {
    let uri = `${this.uri}/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }

  public getCurrentUser = (): Observable<any> => {
    let uri = `${this.baseResourceURI}/users/profiles`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };

  updateFollowStatus(currentUserID: number, postID) {
    let uri = `${this.uri}/${currentUserID}/follow/${postID}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<any[]>(uri, options);
  }

  addPost(post: Post, dealId?: number, entityId?: number): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (dealId) {
      params.dealId = dealId;
    }

    if (entityId) {
      params.entityId = entityId;
    }

    options.params = params;
    return this.httpClient.post(this.uri, post, options);
  }

  getPostsByDeal(dealId: number): Observable<any> {
    let uri = `${this.uri}/dealRelated/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  getPostsByEntity(entityId: number): Observable<any> {
    let uri = `${this.uri}/entityRelated/${entityId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
}
