package com.spring.batch.producer_batch.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Builder
@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class KafkaMsg implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String Id;
    private String title;
    private String firstName;
    private String lastName;
    private String gender;
    private String address;

    @JsonProperty("mobile-number")
    private String mobileNumber;
    private String email;
    @JsonProperty("phone-number")
    private String phoneNumber;
    private String reason;
    private String createdDate;
    private String updatedDate;

}
