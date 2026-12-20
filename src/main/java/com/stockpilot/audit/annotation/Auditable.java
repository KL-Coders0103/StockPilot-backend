package com.stockpilot.audit.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {
    String entityType();     // PRODUCT, SUPPLIER, SALE, PURCHASE_ORDER, etc.
    String action();          // CREATE, UPDATE, DELETE, SUBMIT, RECEIVE, etc.
}