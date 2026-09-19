package com.e_commerce.ECommerceBackend.dto.response;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ProductImageResponse{

         private UUID id;
         private String imageUrl;
         private String altText;
         private Integer displayOrder;

}
