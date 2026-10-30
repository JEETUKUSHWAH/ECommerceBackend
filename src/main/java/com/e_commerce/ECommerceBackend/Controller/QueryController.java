package com.e_commerce.ECommerceBackend.Controller;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Service.AskQueryService;
import com.e_commerce.ECommerceBackend.Service.UserService;
import com.e_commerce.ECommerceBackend.dto.Requests.QueryRequest;
import com.e_commerce.ECommerceBackend.dto.response.ApiResponse;
import com.e_commerce.ECommerceBackend.dto.response.AskQueryResponse;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/query")
@RequiredArgsConstructor
public class QueryController {

    private final AskQueryService  askQueryService;
    private final UserService userService;

    @PostMapping("/ask-query")
    @PreAuthorize(("hasRole('CUSTOMER')"))
    public ResponseEntity<AskQueryResponse> askQuery(Authentication authentication, @Valid @RequestBody QueryRequest queryRequest){

        User user = userService.getUser(authentication);
        AskQueryResponse response = askQueryService.askQuery(user.getUserId(), queryRequest);

        if (response == null){
            return ResponseEntity.badRequest().build();
        }
        else {
            return ResponseEntity.ok(response);
        }
    }

    @GetMapping("/get-all-queries")
    @PreAuthorize(("hasRole('ADMIN')"))
    public ResponseEntity<ApiResponse<PageResponse<AskQueryResponse>>> getAllQueries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "userEmail"));
        return ResponseEntity.ok(ApiResponse.success("Deleted users", askQueryService.getAllQueries(pageable)));
    }

}
