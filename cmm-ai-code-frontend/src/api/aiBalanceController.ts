// @ts-ignore
/* eslint-disable */
import request from '@/service/request'

/** 此处后端没有提供注释 GET /ai/balance */
export async function getDeepSeekBalance(options?: { [key: string]: any }) {
  return request<API.BaseResponseDeepSeekBalanceVO>('/ai/balance', {
    method: 'GET',
    ...(options || {}),
  })
}

/** 此处后端没有提供注释 GET /ai/models */
export async function getDeepSeekModels(options?: { [key: string]: any }) {
  return request<API.BaseResponseDeepSeekModelsVO>('/ai/models', {
    method: 'GET',
    ...(options || {}),
  })
}
