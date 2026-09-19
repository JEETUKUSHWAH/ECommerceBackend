package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.DeletedUser;
import com.e_commerce.ECommerceBackend.Repository.DeletedUserRepository;
import com.e_commerce.ECommerceBackend.dto.response.DeletedUserResponse;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import com.e_commerce.ECommerceBackend.exception.UserNotExistsException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



@Service
@Slf4j
public class DeletedUserService {

    @Autowired
    private DeletedUserRepository deletedUserRepository;


    public DeletedUser getDeletedUserByContact(String contact){
        return deletedUserRepository.findByUserContactNo(contact).orElseThrow(() -> new UserNotExistsException(contact));
    }


    @Transactional(readOnly = true)
    public PageResponse<DeletedUserResponse> getAllDeletedUsers(Pageable pageable) {
        Page<DeletedUser> page =deletedUserRepository.findAll(pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    private DeletedUserResponse toResponse(DeletedUser deletedUser) {

        return new DeletedUserResponse(
                deletedUser.getUserId(),
                deletedUser.getUserName(),
                deletedUser.getUserPassword(),
                deletedUser.getUserPrimaryEmail(),
                deletedUser.getUserContactNo(),
                deletedUser.getUserDOB(),
                deletedUser.getUserAltContactNo(),
                deletedUser.getUserGender(),
                deletedUser.getUserHomeAddress(),
                deletedUser.getUserOfficeAddress(),
                deletedUser.getLastLogin(),
                deletedUser.getCreatedAt(),
                deletedUser.getUpdatedAt()
                );
    }

}
