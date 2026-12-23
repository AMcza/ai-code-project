package com.cmm.aicodemother.genresult.service.impl;

import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.cmm.aicodemother.genresult.entity.User;
import com.cmm.aicodemother.genresult.mapper.UserMapper;
import com.cmm.aicodemother.genresult.service.UserService;
import org.springframework.stereotype.Service;

/**
 * 用户 服务层实现。
 *
 * @author HP
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>  implements UserService{

}
