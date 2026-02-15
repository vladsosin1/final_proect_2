package com.yourproject.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingDates {
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String checkin;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private String checkout;
}
