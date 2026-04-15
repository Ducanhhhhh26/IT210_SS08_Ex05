package com.bookstore.ss08_ex02.dto;

import com.bookstore.ss08_ex02.validation.ValidDateRange;
import com.bookstore.ss08_ex02.validation.ValidTourPrice;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@ValidTourPrice
@ValidDateRange
public class TourDto {

    @NotBlank(message = "Mã tour không được để trống")
    @Pattern(regexp = "^(VN_|INT_)\\d{5}$", message = "Mã tour phải bắt đầu bằng VN_ hoặc INT_ và theo sau là 5 chữ số")
    private String tourCode;

    @NotNull(message = "Giá người lớn không được trống")
    @Positive(message = "Giá người lớn phải lớn hơn 0")
    private Double adultPrice;

    @NotNull(message = "Giá trẻ em không được trống")
    @Positive(message = "Giá trẻ em phải lớn hơn 0")
    private Double childPrice;

    @NotNull(message = "Ngày khởi hành không được để trống")
    @FutureOrPresent(message = "Ngày khởi hành phải từ hôm nay trở đi")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @NotNull(message = "Ngày kết thúc không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    public String getTourCode() { return tourCode; }
    public void setTourCode(String tourCode) { this.tourCode = tourCode; }

    public Double getAdultPrice() { return adultPrice; }
    public void setAdultPrice(Double adultPrice) { this.adultPrice = adultPrice; }

    public Double getChildPrice() { return childPrice; }
    public void setChildPrice(Double childPrice) { this.childPrice = childPrice; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
