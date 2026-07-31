package com.africinvest.utils.annotations;

import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
public @interface RuleEntity {

  boolean show() default true;

  boolean getInheritingFields() default false;

  EntityConverter converter() default @EntityConverter(converterClass = Object.class, converterFunctionName = "");

  String[] comparisonFields() default {"id"};

  String name() default "";

  String attributeName() default "name";

  SubModuleScopeEnum[] customFieldScopes() default {};
}
