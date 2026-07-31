package com.africinvest.utils.annotations;

import com.africinvest.erp.enumerations.ParameterTypeEnum;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD})
public @interface RuleField {

  boolean show() default true;

  String name() default "";

  Class[] entityTypes() default {};

  String[] operators() default {};

  ParameterTypeEnum[] parameterTypes() default {};

  String entityName() default "name";

  boolean alertRoleField() default false;

  Filter[] filter() default {};

  boolean isInherited() default true;

}
