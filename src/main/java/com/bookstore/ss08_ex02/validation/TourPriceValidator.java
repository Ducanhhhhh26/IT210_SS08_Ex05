package com.bookstore.ss08_ex02.validation;

import com.bookstore.ss08_ex02.dto.TourDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TourPriceValidator implements ConstraintValidator<ValidTourPrice, TourDto> {
    @Override
    public boolean isValid(TourDto dto, ConstraintValidatorContext context) {
        if (dto.getAdultPrice() == null || dto.getChildPrice() == null) {
            return true;
        }
        boolean isValid = dto.getChildPrice() <= dto.getAdultPrice();
        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                   .addPropertyNode("childPrice").addConstraintViolation();
        }
        return isValid;
    }
}
