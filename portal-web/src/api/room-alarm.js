import request from '@/utils/request'

export function getConfig() {
  return request.get('/room-alarm/config')
}

export function saveConfig(data) {
  return request.post('/room-alarm/config', data)
}

export function startMonitor() {
  return request.post('/room-alarm/start')
}

export function stopMonitor() {
  return request.post('/room-alarm/stop')
}

export function getRecordPage(params) {
  return request.get('/room-alarm/record/list/page', { params })
}
