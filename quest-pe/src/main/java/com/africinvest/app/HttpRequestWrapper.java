package com.africinvest.app;

import java.io.*;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

public class HttpRequestWrapper extends HttpServletRequestWrapper {

  private final String body;
  private static final int DEFAULT_CHAR_BUFFER_SIZE = 128;

  public HttpRequestWrapper(HttpServletRequest request) {
    super(request);
    StringBuilder stringBuilder = new StringBuilder();
    BufferedReader bufferedReader = null;
    InputStream inputStream = null;

    try {
      inputStream = request.getInputStream();

      if (inputStream != null) {
        bufferedReader = new BufferedReader(new InputStreamReader(inputStream));

        char[] charBuffer = new char[DEFAULT_CHAR_BUFFER_SIZE];
        int bytesRead = -1;

        while ((bytesRead = bufferedReader.read(charBuffer)) > 0) {
          stringBuilder.append(charBuffer, 0, bytesRead);
        }
      } else {
        stringBuilder.append("");
      }
    } catch (IOException ex) {
      System.out.println("Error reading the request body...");
    } finally {
      try {
        bufferedReader.close();
        request.getInputStream().close();
      } catch (IOException ex) {
        System.out.println("Error closing bufferedReader...");
      }
    }

    body = stringBuilder.toString();
  }

  public String getBody() {
    return body;
  }

  @Override
  public ServletInputStream getInputStream() throws IOException {
    final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(body.getBytes());

    ServletInputStream inputStream = new ServletInputStream() {
      public int read() throws IOException {
        return byteArrayInputStream.read();
      }

      @Override
      public boolean isFinished() {
        return false;
      }

      @Override
      public boolean isReady() {
        return false;
      }

      @Override
      public void setReadListener(ReadListener listener) {
      }
    };

    return inputStream;
  }

}
