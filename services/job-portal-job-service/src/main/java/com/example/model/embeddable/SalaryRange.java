package com.example.model.embeddable;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import lombok.*;

import java.math.BigDecimal;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class SalaryRange {
    private BigDecimal minSalary;
    private BigDecimal maxSalary;


}
