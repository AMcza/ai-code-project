package org.example.cmmaicodebacktend.controller;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.cmmaicodebacktend.common.BaseResponse;
import org.example.cmmaicodebacktend.common.ResultUtils;
import org.example.cmmaicodebacktend.model.vo.DeepSeekBalanceVO;
import org.example.cmmaicodebacktend.model.vo.DeepSeekModelsVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * AI 模型余额控制器
 */
@RestController
@RequestMapping("/ai")
@Slf4j
public class AiBalanceController {

    @Value("${langchain4j.open-ai.chat-model.base-url}")
    private String baseUrl;

    @Value("${langchain4j.open-ai.chat-model.api-key}")
    private String apiKey;

    /**
     * 获取 DeepSeek 账户余额
     */
    @GetMapping("/balance")
    public BaseResponse<DeepSeekBalanceVO> getDeepSeekBalance() {
        try {
            // DeepSeek 余额查询接口
            String balanceUrl = baseUrl + "/user/balance";

            HttpResponse response = HttpRequest.get(balanceUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Accept", "application/json")
                    .timeout(10000)
                    .execute();

            if (!response.isOk()) {
                log.error("获取 DeepSeek 余额失败: {}", response.body());
                return ResultUtils.success(null);
            }

            String body = response.body();
            JSONObject json = JSONUtil.parseObj(body);

            DeepSeekBalanceVO balanceVO = new DeepSeekBalanceVO();
            balanceVO.setIsAvailable(json.getBool("is_available", false));

            // 解析余额详情
            JSONArray balanceInfos = json.getJSONArray("balance_infos");
            if (balanceInfos != null && !balanceInfos.isEmpty()) {
                List<DeepSeekBalanceVO.BalanceInfo> infos = new ArrayList<>();
                for (int i = 0; i < balanceInfos.size(); i++) {
                    JSONObject info = balanceInfos.getJSONObject(i);
                    DeepSeekBalanceVO.BalanceInfo balanceInfo = new DeepSeekBalanceVO.BalanceInfo();
                    balanceInfo.setCurrency(info.getStr("currency"));
                    balanceInfo.setTotalBalance(info.getStr("total_balance"));
                    balanceInfo.setGrantedBalance(info.getStr("granted_balance"));
                    balanceInfo.setToppedUpBalance(info.getStr("topped_up_balance"));
                    infos.add(balanceInfo);
                }
                balanceVO.setBalanceInfos(infos);
            }

            return ResultUtils.success(balanceVO);
        } catch (Exception e) {
            log.error("获取 DeepSeek 余额异常", e);
            return ResultUtils.success(null);
        }
    }

    /**
     * 获取 DeepSeek 可用模型列表
     */
    @GetMapping("/models")
    public BaseResponse<DeepSeekModelsVO> getDeepSeekModels() {
        try {
            // DeepSeek 模型列表接口
            String modelsUrl = baseUrl + "/models";

            HttpResponse response = HttpRequest.get(modelsUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Accept", "application/json")
                    .timeout(10000)
                    .execute();

            if (!response.isOk()) {
                log.error("获取 DeepSeek 模型列表失败: {}", response.body());
                return ResultUtils.success(null);
            }

            String body = response.body();
            JSONObject json = JSONUtil.parseObj(body);

            DeepSeekModelsVO modelsVO = new DeepSeekModelsVO();
            modelsVO.setObject(json.getStr("object"));

            // 解析模型列表
            JSONArray dataArray = json.getJSONArray("data");
            if (dataArray != null && !dataArray.isEmpty()) {
                List<DeepSeekModelsVO.ModelInfo> models = new ArrayList<>();
                for (int i = 0; i < dataArray.size(); i++) {
                    JSONObject modelJson = dataArray.getJSONObject(i);
                    DeepSeekModelsVO.ModelInfo modelInfo = new DeepSeekModelsVO.ModelInfo();
                    modelInfo.setId(modelJson.getStr("id"));
                    modelInfo.setObject(modelJson.getStr("object"));
                    modelInfo.setOwnedBy(modelJson.getStr("owned_by"));
                    models.add(modelInfo);
                }
                modelsVO.setData(models);
            }

            return ResultUtils.success(modelsVO);
        } catch (Exception e) {
            log.error("获取 DeepSeek 模型列表异常", e);
            return ResultUtils.success(null);
        }
    }
}
