// 状态字典与格式化工具

export const PRODUCT_STATUS = {
  0: '待审核',
  1: '在售',
  2: '已售出',
  3: '已下架',
  4: '审核驳回'
}

export const ORDER_STATUS = {
  0: '待付款',
  1: '待确认收货',
  2: '已完成',
  3: '已取消',
  4: '已关闭'
}

export const CONDITION = {
  1: '全新',
  2: '九成新',
  3: '八成新',
  4: '明显使用痕迹'
}

export const REPORT_STATUS = {
  0: '待处理',
  1: '已处理',
  2: '已驳回'
}

export function formatPrice(val) {
  const n = Number(val || 0)
  return n.toFixed(2)
}

export function formatTime(str) {
  if (!str) return '-'
  return str.replace('T', ' ').slice(0, 16)
}

// 商品占位图
export const PLACEHOLDER = 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(
  `<svg xmlns="http://www.w3.org/2000/svg" width="600" height="600"><rect width="100%" height="100%" fill="#eef1f6"/><text x="50%" y="50%" fill="#9aa5b1" font-size="28" text-anchor="middle" dominant-baseline="middle">暂无图片</text></svg>`
)

export function resolveImage(url) {
  if (!url) return PLACEHOLDER
  return url
}
