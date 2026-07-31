package com.africinvest.utils.annotations;

import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
public @interface AfricinvestEnumValue {

  AfricinvestEntityEnumType value();

}
