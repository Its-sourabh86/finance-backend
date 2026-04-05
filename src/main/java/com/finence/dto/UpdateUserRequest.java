package com.finence.dto;

import com.finence.model.Role;
import lombok.Data;

@Data
public class UpdateUserRequest {

    private Role role;
    private Boolean active;
}