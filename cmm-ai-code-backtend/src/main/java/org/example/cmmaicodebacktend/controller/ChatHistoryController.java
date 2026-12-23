package org.example.cmmaicodebacktend.controller;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.example.cmmaicodebacktend.annotation.AuthCheck;
import org.example.cmmaicodebacktend.common.BaseResponse;
import org.example.cmmaicodebacktend.common.ResultUtils;
import org.example.cmmaicodebacktend.constant.UserConstant;
import org.example.cmmaicodebacktend.exception.ErrorCode;
import org.example.cmmaicodebacktend.exception.ThrowUtils;
import org.example.cmmaicodebacktend.model.dto.chathistory.ChatHistoryQueryRequest;
import org.example.cmmaicodebacktend.model.entity.User;
import org.example.cmmaicodebacktend.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.example.cmmaicodebacktend.model.entity.ChatHistory;
import org.example.cmmaicodebacktend.service.ChatHistoryService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 对话历史 控制层。
 *
 * @author HP
 */
@RestController
@RequestMapping("/chatHistory")
public class ChatHistoryController {

    @Autowired
    private ChatHistoryService chatHistoryService;

    @Resource
    private UserService userService;

    /**
     * 分页查询某一个应用的对话历史
     * @param appId
     * @param pageSize
     * @param lastCreateTime
     * @param request
     * @return
     */
    @GetMapping("/app/{appId}")
    public BaseResponse<Page<ChatHistory>> listAppChatHistory(@PathVariable Long appId,
                                                              @RequestParam(defaultValue = "10") int pageSize,
                                                              @RequestParam(required = false) LocalDateTime lastCreateTime,
                                                              HttpServletRequest request) {
        User loginUser=userService.getLoginUser(request);
        Page<ChatHistory> result=chatHistoryService.listAppChatHistoryByPage(appId,pageSize,lastCreateTime,loginUser);
        return ResultUtils.success(result);
    }

    /**
     * 管理员分页查询所有对话历史
     * @param chatHistoryQueryRequest
     * @return
     */
    @PostMapping("/admin/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<ChatHistory>> listAppChatHistoryByPageForAdmin(@RequestBody ChatHistoryQueryRequest chatHistoryQueryRequest){
        ThrowUtils.throwIf(chatHistoryQueryRequest==null, ErrorCode.PARAMS_ERROR);
        long pageNum=chatHistoryQueryRequest.getPageNum();
        long pageSize=chatHistoryQueryRequest.getPageSize();
        //查询数据
        QueryWrapper queryWrapper=chatHistoryService.getQueryWrapper(chatHistoryQueryRequest);
        Page<ChatHistory> result=chatHistoryService.page(Page.of(pageNum,pageSize),queryWrapper);
        return ResultUtils.success(result);
    }
}

