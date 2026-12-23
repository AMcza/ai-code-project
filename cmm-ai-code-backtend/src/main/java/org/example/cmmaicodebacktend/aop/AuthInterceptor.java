package org.example.cmmaicodebacktend.aop;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.cmmaicodebacktend.annotation.AuthCheck;
import org.example.cmmaicodebacktend.exception.BusinessException;
import org.example.cmmaicodebacktend.exception.ErrorCode;
import org.example.cmmaicodebacktend.model.entity.User;
import org.example.cmmaicodebacktend.model.enums.UserRoleEnum;
import org.example.cmmaicodebacktend.service.UserService;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.condition.RequestConditionHolder;

@Aspect
@Component
public class AuthInterceptor {

    @Resource
    private UserService userService;

    @Around("@annotation(authCheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {
        String mustRole= authCheck.mustRole();
        //获取当前请求域->HttpServletRequest
        RequestAttributes requestAttributes= RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request=((ServletRequestAttributes)requestAttributes).getRequest();
        //当前登录用户
        User loginUser=userService.getLoginUser(request);
        UserRoleEnum mustRoleEnum=UserRoleEnum.getEnumByValue(mustRole);
        //不需要权限,放行
        if(mustRoleEnum==null){
            return joinPoint.proceed();
        }
        //需要权限,判断是否拥有权限
        UserRoleEnum userRoleEnum=UserRoleEnum.getEnumByValue(loginUser.getUserRole());
        //没有权限，拒绝
        if(userRoleEnum==null){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        //要求必须有管理员权限
        if(UserRoleEnum.ADMIN.equals(mustRoleEnum) && !UserRoleEnum.ADMIN.equals(userRoleEnum)){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        //通过权限校验，放行
        return joinPoint.proceed();

    }
}
