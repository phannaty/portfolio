package com.phannaty.portfolio.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * DTO = Data Transfer Object.
 * This is the shape of data sent to the API consumer (your Vue.js frontend).
 * Laravel equivalent: a Resource class (app/Http/Resources/ProfileResource.php)
 *
 * @Data   → Lombok: auto-generates getters, setters, equals, hashCode, toString
 * @Builder → Lombok: lets you build the object with ProfileDto.builder().name("...").build()
 */
@Data
@Builder
public class ProfileDto {

    private String name;
    private String title;
    private String summary;
    private String email;
    private String phone;
    private String website;
    private String location;
    private List<String> openToWork;
}
