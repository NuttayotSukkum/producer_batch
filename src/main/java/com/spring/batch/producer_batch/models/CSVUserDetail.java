package com.spring.batch.producer_batch.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class CSVUserDetail {

    @NotBlank
    @Size(max = 4)
    private String title;

    @NotBlank
    @Size(max = 20)
    private String firstName;

    @NotBlank
    @Size(max = 20)
    private String lastName;

    @NotBlank
    @Size(max = 6)
    private String gender;

    @NotBlank
    private String address;

    @NotBlank
    @Pattern(regexp = "^\\d{10}$", message = "mobile number must be 10 digit")
    private String mobileNumber;

    @NotBlank
    private String email;

    private String phoneNimber;
    private String reason;
    private String dateTime;
    private String createdDate;
    private String updatedDate;
}
