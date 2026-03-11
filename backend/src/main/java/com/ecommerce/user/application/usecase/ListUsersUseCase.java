package com.ecommerce.user.application.usecase;

import com.ecommerce.user.application.dto.UserSummary;
import com.ecommerce.user.application.port.UserListRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ListUsersUseCase {

    private final UserListRepository userListRepository;

    @Transactional(readOnly = true)
    public Page<UserSummary> execute(Pageable pageable) {
        return userListRepository.findAll(pageable);
    }
}
