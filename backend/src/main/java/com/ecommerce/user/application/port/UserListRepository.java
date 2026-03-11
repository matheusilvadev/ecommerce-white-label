package com.ecommerce.user.application.port;

import com.ecommerce.user.application.dto.UserSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserListRepository {
    Page<UserSummary> findAll(Pageable pageable);
}
