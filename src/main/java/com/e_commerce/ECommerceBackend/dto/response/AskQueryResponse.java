package com.e_commerce.ECommerceBackend.dto.response;
import java.util.UUID;

public record AskQueryResponse(

        UUID queryId,
        UUID userId,
        String userEmail,
        String subject,
        String message

) {

    public AskQueryResponse response(UUID queryId, UUID userId, String userEmail, String subject, String message ) {
        return  new AskQueryResponse(queryId, userId,userEmail, subject, message);
    }

}
