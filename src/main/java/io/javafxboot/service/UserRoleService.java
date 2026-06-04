package io.javafxboot.service;

import java.util.List;

public interface UserRoleService {

    List<Long> getRoleIdsByUserId(Long userId);

    void assignRoles(Long userId, List<Long> roleIds);
}
