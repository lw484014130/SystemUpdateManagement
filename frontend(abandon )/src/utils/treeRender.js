export function escapeHtml(str) {
  if (!str) return ''
  return str.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;')
}

const SRC_PATHS = {
  java: ['src/main/java/', 'src\\main\\java\\'],
  resources: ['src/main/resources/', 'src\\main\\resources\\'],
  webapp: ['src/main/webapp/', 'src\\main\\webapp\\']
}
const JAVA_ROOTS = ['com/', 'org/', 'net/', 'cn/', 'io/']

export function stripFilePath(path, groupType) {
  const markers = SRC_PATHS[groupType] || []
  for (const m of markers) {
    const idx = path.indexOf(m)
    if (idx >= 0) return path.substring(idx + m.length)
  }
  if (groupType === 'java') {
    for (const r of JAVA_ROOTS) {
      const ri = path.indexOf('/' + r)
      if (ri >= 0) return path.substring(ri + 1)
      if (path.indexOf(r) === 0) return path
    }
  }
  return path
}

export function buildDirTree(files, groupType) {
  const root = { name: '', path: '', children: {}, files: [] }
  for (const f of files) {
    const rawPath = f.path || f.name || ''
    const filePath = stripFilePath(rawPath, groupType)
    const parts = filePath.split('/')
    let current = root
    let currentPath = ''
    for (let j = 0; j < parts.length - 1; j++) {
      currentPath = currentPath ? currentPath + '/' + parts[j] : parts[j]
      if (!current.children[parts[j]]) {
        current.children[parts[j]] = { name: parts[j], path: currentPath, children: {}, files: [] }
      }
      current = current.children[parts[j]]
    }
    current.files.push(f)
  }
  return root
}

export function countFilesInNode(node) {
  let count = node.files.length
  for (const key of Object.keys(node.children)) {
    count += countFilesInNode(node.children[key])
  }
  return count
}

export function collectDirFiles(node) {
  const result = [...node.files]
  for (const key of Object.keys(node.children)) {
    result.push(...collectDirFiles(node.children[key]))
  }
  return result
}
