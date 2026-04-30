import { reactive } from 'vue'
import { collectDirFiles } from '../utils/treeRender.js'

export function useTreeState() {
  const state = reactive({
    projects: [],
    fileData: [],
    expanded: {},
    checkedFiles: {},
    loadingProjects: false,
    loadingFiles: {},
    projectRoot: '',
    _dirTreeCache: {}
  })

  function reset() {
    state.projects = []
    state.fileData = []
    Object.keys(state.expanded).forEach(k => delete state.expanded[k])
    Object.keys(state.checkedFiles).forEach(k => delete state.checkedFiles[k])
    state.loadingProjects = false
    Object.keys(state.loadingFiles).forEach(k => delete state.loadingFiles[k])
    state.projectRoot = ''
    state._dirTreeCache = {}
  }

  function toggleExpand(key) {
    state.expanded[key] = !state.expanded[key]
    if (!state.expanded[key]) delete state.expanded[key]
  }

  function isExpanded(key) { return !!state.expanded[key] }

  function isChecked(projectId, filePath) {
    return state.checkedFiles[projectId]?.has(filePath) || false
  }

  function toggleFile(projectId, filePath) {
    if (!state.checkedFiles[projectId]) state.checkedFiles[projectId] = new Set()
    const set = state.checkedFiles[projectId]
    set.has(filePath) ? set.delete(filePath) : set.add(filePath)
  }

  function toggleGroup(projectId, groupFiles, checked) {
    if (!state.checkedFiles[projectId]) state.checkedFiles[projectId] = new Set()
    const set = state.checkedFiles[projectId]
    for (const f of groupFiles) { checked ? set.add(f.path) : set.delete(f.path) }
  }

  function toggleProject(projectId, allFiles, checked) {
    state.checkedFiles[projectId] = new Set()
    if (checked) { for (const f of allFiles) state.checkedFiles[projectId].add(f.path) }
  }

  function toggleDir(projectId, node, checked) {
    if (!state.checkedFiles[projectId]) state.checkedFiles[projectId] = new Set()
    const set = state.checkedFiles[projectId]
    const files = collectDirFiles(node)
    for (const f of files) { checked ? set.add(f.path) : set.delete(f.path) }
  }

  function isGroupAllChecked(projectId, groupFiles) {
    const set = state.checkedFiles[projectId]
    if (!set || set.size === 0) return false
    return groupFiles.every(f => set.has(f.path))
  }

  function isDirAllChecked(projectId, node) {
    const files = collectDirFiles(node)
    if (files.length === 0) return false
    const set = state.checkedFiles[projectId]
    if (!set || set.size === 0) return false
    return files.every(f => set.has(f.path))
  }

  function isDirSomeChecked(projectId, node) {
    const set = state.checkedFiles[projectId]
    if (!set || set.size === 0) return false
    return collectDirFiles(node).some(f => set.has(f.path))
  }

  function isProjectAllChecked(projectId, allFiles) {
    if (!allFiles || allFiles.length === 0) return false
    const set = state.checkedFiles[projectId]
    if (!set || set.size === 0) return false
    return allFiles.every(f => set.has(f.path))
  }

  function getSelectedFiles() {
    const result = {}
    for (const pid of Object.keys(state.checkedFiles)) {
      const files = Array.from(state.checkedFiles[pid])
      if (files.length > 0) result[pid] = files
    }
    return result
  }

  function getTotalChecked() {
    let count = 0
    for (const pid of Object.keys(state.checkedFiles)) {
      count += state.checkedFiles[pid].size
    }
    return count
  }

  function getProjectFiles(projectId) {
    return state.fileData.find(f => f.projectId === projectId) || null
  }

  function getAllProjectFiles(projectId) {
    const proj = getProjectFiles(projectId)
    if (!proj) return []
    const all = []
    for (const g of proj.groups) all.push(...g.files)
    return all
  }

  return {
    state, reset, toggleExpand, isExpanded, isChecked, toggleFile,
    toggleGroup, toggleProject, toggleDir, isGroupAllChecked,
    isDirAllChecked, isDirSomeChecked, isProjectAllChecked,
    getSelectedFiles, getTotalChecked, getProjectFiles, getAllProjectFiles
  }
}
