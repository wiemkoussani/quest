package com.africinvest.utils.mailing;

import java.io.IOException;
import java.util.Optional;
import jakarta.mail.MessagingException;
import jakarta.mail.Store;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public abstract class GenericMailUtil {

  public Optional<Store> connect() {
    return Optional.empty();
  }

  public boolean isMailBounced(Mail mailToVerify) throws MessagingException, IOException {
    return false;
  }
}
