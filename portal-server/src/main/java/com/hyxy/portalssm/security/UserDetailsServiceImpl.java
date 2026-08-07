package com.hyxy.portalssm.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hyxy.portalssm.entity.Permission;
import com.hyxy.portalssm.entity.User;
import com.hyxy.portalssm.mapper.PermissionMapper;
import com.hyxy.portalssm.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserMapper userMapper;
    private final PermissionMapper permissionMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .last("limit 1"));
        if (user == null) {
            throw new UsernameNotFoundException("账号不存在");
        }
        List<String> permissions = permissionMapper.selectPermissionListByRoleId(user.getRoleId())
                .stream()
                .map(Permission::getPermissionKey)
                .collect(Collectors.toList());
        return new LoginUser(user, permissions);
    }
}
