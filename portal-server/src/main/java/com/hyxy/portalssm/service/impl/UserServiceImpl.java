package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hyxy.portalssm.dto.BindDeptRequest;
import com.hyxy.portalssm.dto.LoginRequest;
import com.hyxy.portalssm.dto.LoginResponse;
import com.hyxy.portalssm.dto.PasswordChangeRequest;
import com.hyxy.portalssm.entity.Menu;
import com.hyxy.portalssm.entity.User;
import com.hyxy.portalssm.mapper.UserMapper;
import com.hyxy.portalssm.security.JwtUtil;
import com.hyxy.portalssm.security.LoginUser;
import com.hyxy.portalssm.service.MenuService;
import com.hyxy.portalssm.service.UserService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");
    private final UserMapper userMapper;
    private final MenuService menuService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User findByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .last("limit 1"));
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("用户名或密码错误");
        } catch (DisabledException e) {
            throw new DisabledException("账号已被冻结");
        }

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        User user = loginUser.getUser();
        List<String> permissions = loginUser.getPermissions();
        List<Menu> menuList = menuService.selectMenuListByRoleId(user.getRoleId());

        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRoleId(), permissions);

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserInfo(user);
        response.setMenuList(menuList);
        response.setPermissions(permissions);
        return response;
    }

    @Override
    public void changePassword(PasswordChangeRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            throw new IllegalArgumentException("未登录");
        }
        Long userId = loginUser.getUser().getId();
        User dbUser = userMapper.selectById(userId);
        if (dbUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (!passwordEncoder.matches(request.getPassword(), dbUser.getPassword())) {
            throw new IllegalArgumentException("原密码不正确");
        }
        if (request.getPassword().equals(request.getPassword1())) {
            throw new IllegalArgumentException("原密码和新密码相同");
        }
        if (!request.getPassword1().equals(request.getPassword2())) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }
        User update = new User();
        update.setId(userId);
        update.setPassword(passwordEncoder.encode(request.getPassword1()));
        userMapper.updateById(update);
    }

    @Override
    public Result getListForPage(int pno, int psize, String username, String sortField, String sortType) {
        Page<User> page = new Page<>(pno, psize);
        IPage<User> userIPage = userMapper.getListForPage(page, username, sortField, sortType);
        return Result.end(200, page.getRecords(), "查询成功", page.getTotal());
    }

    @Override
    public User selectById(Long id) {
        return userMapper.selectJoin(id);
    }

    @Override
    public void insert(User entity) {
        User user = userMapper.selectById(entity.getId());
        if (user != null) {
            throw new IllegalArgumentException("用户已存在");
        }
        userMapper.insert(entity);
    }

    @Override
    public void update(User entity) {
        User user = userMapper.selectById(entity.getId());
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        userMapper.updateById(entity);
    }

    @Override
    public void deleteById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        userMapper.deleteById(id);
    }

    @Override
    public void bindDept(BindDeptRequest bindDeptRequest) {
        User user = userMapper.selectById(bindDeptRequest.getId());
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        user.setDeptId(bindDeptRequest.getDeptId());
        userMapper.updateById(user);
    }

    @Override
    public List<User> getList() {
        return userMapper.selectList(null);
    }

    @Override
    public List<User> list() {
        return userMapper.selectList(null);
    }

    @Override
    public User getByDeptId(long id) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getDeptId, id)
                .last("limit 1");
        return userMapper.selectOne(queryWrapper);
    }

    @Override
    public User selectByRoleId(long id) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getRoleId, id)
                .last("limit 1");
        return userMapper.selectOne(queryWrapper);
    }

    @Override
    public User selectByName(String username) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username)
                .last("limit 1");
        return userMapper.selectOne(queryWrapper);
    }

}