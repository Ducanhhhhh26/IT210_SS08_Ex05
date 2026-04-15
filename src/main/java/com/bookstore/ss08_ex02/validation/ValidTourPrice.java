package com.bookstore.ss08_ex02.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = TourPriceValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTourPrice {
    String message() default "Giá trẻ em phải nhỏ hơn hoặc bằng giá người lớn";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
