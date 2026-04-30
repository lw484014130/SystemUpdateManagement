const BASE_URL = '/rest'

function handleResponse(resp) {
  return resp.json().then(result => {
    if (result.code === 1) {
      return result.data || {}
    }
    throw new Error(result.text || '请求失败')
  })
}

function get(endpoint, params) {
  let url = BASE_URL + endpoint
  if (params) {
    const qs = Object.keys(params)
      .filter(k => params[k] !== undefined && params[k] !== null)
      .map(k => `${k}=${encodeURIComponent(params[k])}`)
      .join('&')
    if (qs) url += '?' + qs
  }
  return fetch(url, { method: 'GET', headers: { Accept: 'application/json' } }).then(handleResponse)
}

function post(endpoint, data) {
  return fetch(BASE_URL + endpoint, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data || {})
  }).then(handleResponse)
}

function put(endpoint, data) {
  return fetch(BASE_URL + endpoint, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data || {})
  }).then(handleResponse)
}

function del(endpoint) {
  return fetch(BASE_URL + endpoint, {
    method: 'DELETE',
    headers: { Accept: 'application/json' }
  }).then(handleResponse)
}

export default {
  getConfig: () => get('/config'),
  saveConfig: (config) => put('/config', config),
  listPackages: (pageIndex, pageSize, projectId) => {
    const params = { pageIndex, pageSize }
    if (projectId) params.projectId = projectId
    return get('/pack', params)
  },
  getPackageDetail: (rowguid) => get('/pack/' + rowguid),
  deletePackage: (rowguid) => del('/pack/' + rowguid),
  downloadPackage: (rowguid) => window.open(BASE_URL + '/pack/' + rowguid + '/download', '_blank'),
  getPackageStructure: (rowguid) => get('/pack/' + rowguid + '/structure'),
  listProjects: () => get('/project'),
  saveProject: (data) => post('/project', data),
  deleteProject: (id) => del('/project/' + id),
  setDefaultProject: (id) => put('/project/' + id + '/default'),
  scanProjects: (rootDir) => post('/scan', { rootDir }),
  getProjectFiles: (projectRoot, projects) => post('/scan/files', { projectRoot, projects }),
  createPackage: (data) => post('/build', data),
  retryPackage: (rowguid) => post('/build/' + rowguid + '/retry')
}

export const STATUS = {
  COMPLETED: 'completed',
  PACKING: 'packing',
  FAILED: 'failed',
  PUSHED: 'pushed'
}

export const PAGE_SIZE = 10
