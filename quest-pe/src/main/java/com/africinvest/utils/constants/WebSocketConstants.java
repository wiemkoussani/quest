package com.africinvest.utils.constants;

import java.util.concurrent.TimeUnit;

public final class WebSocketConstants {

  public WebSocketConstants() {
  }

  public static final int ONE_MB = (int) Math.pow(1024, 2);  // 1,048,576 bytes

  // Default configuration values
  public static final int DEFAULT_MESSAGE_SIZE = ONE_MB;
  public static final int DEFAULT_BUFFER_SIZE = ONE_MB;

  public static final int DEFAULT_SEND_TIMEOUT = Math.toIntExact(TimeUnit.SECONDS.toMillis(20));  // 20000 ms
}
