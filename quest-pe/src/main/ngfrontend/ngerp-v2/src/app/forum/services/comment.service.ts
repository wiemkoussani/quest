import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { Comment } from '../models/comment';
@Injectable({
  providedIn: 'root',
})
export class CommentService extends BaseHttpService {
  private uri = `${this.baseResourceURI}/forum/comments`;

  constructor(private httpClient: HttpClient) {
    super('');
  }
  findByPostId = (postId): Observable<any> => {
    let uri = `${this.uri}/${postId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };
  createComment(idPost: number, comment: Comment): Observable<any> {
    let uri = `${this.uri}/${idPost}`;
    return this.httpClient.post(uri, comment);
  }
  removeComment = (commentId: number): Observable<any> => {
    let uri = `${this.uri}/${commentId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<any>(uri, options);
  };

  getUsers = (): Observable<any> => {
    let uri = `${this.baseResourceURI}/users`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  saveReaction(commentReaction: any, commentId: number) {
    let uri = `${this.uri}/reaction/${commentId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, commentReaction);
  }

  deleteReaction(commentReaction: any, commentId: number) {
    let uri = `${this.uri}/reaction/${commentId}`;
    let options = { ...this.options, body: commentReaction };
    options.params = {};
    options.withCredentials = true;
    return this.httpClient.delete<any>(uri, options);
  }
}
