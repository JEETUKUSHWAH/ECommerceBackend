package com.e_commerce.ECommerceBackend.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserResponse {
    private UUID id;
    private String userName;
    private String userPrimaryEmail;
    private String userContactNo;
    private LocalDate userDOB;
    private String userAltContactNo;
    private String userGender;
    private String userHouseNo;
    private String homeLocality;
    private String homeDistrict;
    private String homeCity;
    private String homeZipCode;
    private String homeState;
    private String userOfficeBuilding;
    private String officeLocality;
    private String officeApartment;
    private String officeCompanyName;
    private String officeDistrict;
    private String officeCity;
    private String officeZipCode;
    private String officeState;

}
