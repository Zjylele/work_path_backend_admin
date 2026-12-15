package com.workpath.backend;

import com.workpath.backend.dto.RegisterDTO;
import com.workpath.backend.mapper.UserMapper;
import com.workpath.backend.service.UserService;
import com.workpath.backend.common.BusinessException;
import com.workpath.backend.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegistrationTest {
    @Test
    void concurrentDuplicateIsReportedAsConflict() {
        UserMapper mapper = mock(UserMapper.class);
        when(mapper.insert(any(User.class))).thenThrow(new DuplicateKeyException("duplicate"));
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername("reviewer");
        dto.setPassword("example-pass");
        BusinessException error = assertThrows(BusinessException.class,
                () -> new UserService(mapper, null).register(dto));
        assertEquals(409, error.getCode());
    }
}
