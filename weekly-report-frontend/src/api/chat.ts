import request from './request'

export interface AiReply {
  prompt: string
  reply: string
}

export interface ResultBody<T> {
  code: number
  message: string
  data: T
}

/**
 * 调用 Spring AI 接口，发送用户消息并获取模型回复
 */
export function sendChatMessage(message: string) {
  return request.get<ResultBody<AiReply>>('/test/ai', {
    params: { message },
    timeout: 60000
  })
}
