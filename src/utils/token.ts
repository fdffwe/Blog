/**
 * JWT 前端工具（仅用于登录态校验，不负责签发）
 * JWT 结构：header.payload.signature，payload 为 base64url 编码的 JSON
 */

interface JwtPayload {
  exp?: number
  [key: string]: unknown
}

/**
 * 解码 JWT 的 payload 部分（base64url → UTF-8 JSON），失败返回 null
 */
export function decodeJwtPayload(token: string): JwtPayload | null {
  try {
    const payloadPart = token.split('.')[1]
    if (!payloadPart) return null
    // base64url 转标准 base64：- 和 _ 分别对应 + 和 /，并补齐 padding
    const base64 = payloadPart.replace(/-/g, '+').replace(/_/g, '/')
    const padded = base64 + '='.repeat((4 - (base64.length % 4)) % 4)
    // atob 得到的是字节串，用 TextDecoder 正确解码 UTF-8（用户名可能含中文）
    const bytes = Uint8Array.from(atob(padded), (c) => c.charCodeAt(0))
    return JSON.parse(new TextDecoder().decode(bytes)) as JwtPayload
  } catch {
    return null
  }
}

/**
 * 判断 JWT 是否已过期
 * 无 exp 字段 / 解码失败 / 已过期 均视为过期（返回 true）
 */
export function isTokenExpired(token: string): boolean {
  const payload = decodeJwtPayload(token)
  if (!payload) return true
  const exp = payload.exp
  if (typeof exp !== 'number') return true
  return exp * 1000 <= Date.now()
}
