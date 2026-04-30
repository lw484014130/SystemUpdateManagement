export function formatSize(bytes) {
  if (!bytes) return '-'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1024 / 1024).toFixed(1) + ' MB'
}

export function statusText(status) {
  const map = {
    completed: '已完成',
    packing: '打包中',
    failed: '打包失败',
    pushed: '已推送',
    update_success: '更新成功',
    update_failed: '更新失败'
  }
  return map[status] || status
}

export function simplifyProjects(projectsJson) {
  if (!projectsJson) return []
  try {
    const arr = JSON.parse(projectsJson)
    const flat = []
    for (const item of arr) {
      if (Array.isArray(item)) flat.push(...item)
      else flat.push(item)
    }
    return flat.map(p => { const parts = String(p).split('/'); return parts[parts.length - 1] })
  } catch (e) { return [] }
}
