package com.africinvest.erp.controller.commons;

import java.beans.PropertyEditorSupport;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

@ControllerAdvice
public class StringValidationControllerAdvice {

  @InitBinder
  public void bindStringCleaner(WebDataBinder webDataBinder) {
    StringCleaner stringCleaner = new StringCleaner();
    webDataBinder.registerCustomEditor(String.class, stringCleaner);
  }

  static public class StringCleaner extends PropertyEditorSupport {

    @Override
    public void setAsText(String text) {
      if (text == null) {
        setValue(null);
      } else {
        String safe = Jsoup.clean(text, Safelist.simpleText());
        System.out.println(safe);
        setValue(safe);
      }
    }

  }

}
