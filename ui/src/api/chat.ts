import { BASE_URL } from "../const";

// 聊天接口请求参数
interface ChatParams {
  model?: string;
  chatId?: string;
  deepThink?: boolean;
  onlineSearch?: boolean;
}

/**
 * 获取聊天响应
 *
 * @param prompt 聊天提示
 * @param callback 回调函数，用于处理聊天响应
 * @param params 聊天参数
 * @returns 聊天响应
 */
export const getChat = async (
  prompt: string,
  callback?: (value: Uint8Array) => void,
  params?: ChatParams
): Promise<Response> => {
  const { model, chatId, onlineSearch, deepThink } = params || {};

  let res: Response;

  // 联网搜索
  if (onlineSearch) {
    console.log("onlineSearch", onlineSearch);
    res = await fetch(BASE_URL + "/search", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: prompt,
    });
    console.log("联网搜索响应状态:", res.status, res.statusText);
  } else if (deepThink) { // 深度思考
    res = await fetch(BASE_URL + "/deep-thinking/chat", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        model: model || "",
        chatId: chatId || "",
      },
      body: prompt,
    });
  } else { // 普通聊天
    res = await fetch(BASE_URL + "/chat", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        model: model || "",
        chatId: chatId || "",
      },
      body: prompt,
    });
  }

  // 处理响应
  const reader = res.body?.getReader();
  if (!reader) {
    throw new Error("Failed to get response reader");
  }

  await reader.read().then(function process({ done, value }) {
    if (done) return;
    callback?.(value);
    return reader.read().then(process);
  });

  return res;
};
