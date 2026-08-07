/** 可排序列始终显示箭头：当前降序为 ↓，其余为 ↑ */
export function sortArrow(query, field) {
  if (query.sortField === field && query.sortType === 'desc') return ' ↓'
  return ' ↑'
}

/**
 * 箭头与点击一致：显示 ↑ 时点击 → ↓；显示 ↓ 时点击 → ↑
 * （避免首次点击仍停留在升序导致箭头不变）
 */
export function applySortToggle(query, field) {
  if (query.sortField === field && query.sortType === 'desc') {
    query.sortType = 'asc'
  } else {
    query.sortField = field
    query.sortType = 'desc'
  }
}
