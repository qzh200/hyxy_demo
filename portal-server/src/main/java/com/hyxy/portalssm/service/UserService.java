package com.hyxy.portalssm.service;

import com.hyxy.portalssm.dto.BindDeptRequest;
import com.hyxy.portalssm.dto.LoginRequest;
import com.hyxy.portalssm.dto.LoginResponse;
import com.hyxy.portalssm.dto.PasswordChangeRequest;
import com.hyxy.portalssm.entity.User;
import com.hyxy.portalssm.util.Result;

import java.util.List;

public interface UserService {

    User findByUsername(String username);

    LoginResponse login(LoginRequest request);

    void changePassword(PasswordChangeRequest request);

    Result getListForPage(int pno, int psize, String username, String sortField, String sortType);

    User selectById(Long id);

    void insert(User entity);

    void update(User entity);

    void deleteById(Long id);

    void bindDept(BindDeptRequest bindDeptRequest);

    List<User> getList();

    List<User> list();

    User getByDeptId(long id);

    User selectByRoleId(long id);

    User selectByName(String username);
}
