package com.example.adaptivetimeout.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AdaptiveTimeout {
    String qualifier(); // Logical operation name
    String message() default "Server took too long to process this request";
}