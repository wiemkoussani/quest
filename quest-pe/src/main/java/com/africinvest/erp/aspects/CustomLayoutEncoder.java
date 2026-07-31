package com.africinvest.erp.aspects;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;

public class CustomLayoutEncoder extends LayoutWrappingEncoder<ILoggingEvent> {

  private int maxLineLength;

  public void setMaxLineLength(int maxLineLength) {
    this.maxLineLength = maxLineLength;
  }

  @Override
  public byte[] encode(ILoggingEvent event) {
    byte[] encoded = super.encode(event);
    if (maxLineLength > 0) {
      return wrapLines(encoded);
    }
    return encoded;
  }

  private boolean isSeparator(char c) {
    return Character.isWhitespace(c) || isPunctuation(c);
  }

  private boolean isPunctuation(char c) {
    return !Character.isLetterOrDigit(c) && !Character.isWhitespace(c);
  }

  private byte[] wrapLines(byte[] input) {
    String message = new String(input);
    StringBuilder stringBuilder = new StringBuilder();
    int startIndex = 0;
    int endIndex = maxLineLength;

    while (endIndex < message.length()) {
      int lastSeparator = -1;

      for (int i = endIndex; i >= startIndex; i--) {
        char c = message.charAt(i);

        if (isSeparator(c)) {
          lastSeparator = i;
          break;
        }
      }

      if (lastSeparator > startIndex) {
        stringBuilder.append(message, startIndex, lastSeparator).append(System.lineSeparator());
        startIndex = lastSeparator + 1;
        endIndex = startIndex + maxLineLength;
      } else {
        stringBuilder.append(message, startIndex, endIndex).append(System.lineSeparator());
        startIndex = endIndex;
        endIndex += maxLineLength;
      }
    }

    if (startIndex < message.length()) {
      stringBuilder.append(message.substring(startIndex));
    }

    return stringBuilder.toString().getBytes();
  }


}

