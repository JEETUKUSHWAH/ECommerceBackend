package com.e_commerce.ECommerceBackend.dto.Requests;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryRequest {

    @NotBlank(message = "user email is required")
    private String userEmail;

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "message is required")
    private String message;

}
