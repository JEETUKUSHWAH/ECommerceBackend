package com.e_commerce.ECommerceBackend.Service;
import com.e_commerce.ECommerceBackend.Entity.Admin;
import com.e_commerce.ECommerceBackend.Entity.Query;
import com.e_commerce.ECommerceBackend.Repository.AskQueryRepository;
import com.e_commerce.ECommerceBackend.dto.Requests.QueryRequest;
import com.e_commerce.ECommerceBackend.dto.response.AdminResponseDTO;
import com.e_commerce.ECommerceBackend.dto.response.AskQueryResponse;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AskQueryService {

    private final AskQueryRepository askQueryRepository;

    @Transactional
    public AskQueryResponse askQuery(UUID userId, QueryRequest queryRequest) {

        Query  query = Query.builder()
                .userId(userId)
                .subject(queryRequest.getSubject())
                .message(queryRequest.getMessage())
                .userEmail(queryRequest.getUserEmail())
                .build();

        query = askQueryRepository.save(query);
        return toResponse(query);

    }

    @Transactional(readOnly = true)
    public PageResponse<AskQueryResponse> getAllQueries(Pageable pageable) {
        Page<Query> page =askQueryRepository.findAll(pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    private AskQueryResponse toResponse(Query query) {
        return new AskQueryResponse(
                query.getQueryId(),
                query.getUserId(),
                query.getUserEmail(),
                query.getSubject(),
                query.getMessage()
                );
    }

}
