import request from '@/utils/http'
import api from '@/utils/api'

export function fetchList(query) {
  return request({
    url: 'remenbangdan/list',
    method: 'get',
    params: query
  })
}

export function fetchItem(id) {
  return request({
    url: 'remenbangdan/info/' + id,
    method: 'get'
  })
}

export function createItem(data) {
  return request({
    url: 'remenbangdan/save',
    method: 'post',
    data
  })
}

export function updateItem(data) {
  return request({
    url: 'remenbangdan/update',
    method: 'post',
    data
  })
}

export function deleteItem(id) {
  return request({
    url: 'remenbangdan/delete',
    method: 'post',
    data: [id]
  })
}

export function updateHot() {
  return request({
    url: 'remenbangdan/updateHot',
    method: 'post'
  })
}

export function fetchEditorCandidates(query) {
  return request({
    url: 'remenbangdan/editorCandidates',
    method: 'get',
    params: query
  })
}

export function saveEditorTop10(data) {
  return request({
    url: 'remenbangdan/saveEditorTop10',
    method: 'post',
    data
  })
}
