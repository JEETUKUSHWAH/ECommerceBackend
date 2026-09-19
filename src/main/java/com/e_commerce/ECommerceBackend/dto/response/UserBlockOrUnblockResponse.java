package com.e_commerce.ECommerceBackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserBlockOrUnblockResponse {

    private UUID userId;
    private String contactNumber;
    private String userName;
    private String userEmail;
    private String message;

}
