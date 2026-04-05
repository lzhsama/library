package com.library.dto.request.Usage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsageByDateTrend {
    private LocalDate date;
    private double rate;
}
