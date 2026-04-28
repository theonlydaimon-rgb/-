import axios from 'axios'
import router from '@/router/router-static'
import storage from '@/utils/storage'

const http = axios.create({
    timeout: 1000 * 86400,
    withCredentials: true,
    baseURL: '/springboot49c2c',
    headers: {
        'Content-Type': 'application/json; charset=utf-8'
    }
})

function clearLoginState() {
    storage.remove('Token')
    storage.remove('role')
    storage.remove('sessionTable')
    storage.remove('adminName')
}

function redirectToLogin() {
    if (router.currentRoute && router.currentRoute.name !== 'login') {
        router.replace({ name: 'login' })
    }
}

// request interceptor
http.interceptors.request.use(config => {
    const token = storage.get('Token')
    if (token) {
        config.headers.Token = token
    } else if (config.headers && config.headers.Token) {
        delete config.headers.Token
    }
    return config
}, error => Promise.reject(error))

// response interceptor
http.interceptors.response.use(response => {
    if (response.data && Number(response.data.code) === 401) {
        clearLoginState()
        redirectToLogin()
    }
    return response
}, error => {
    if (error && error.response && Number(error.response.status) === 401) {
        clearLoginState()
        redirectToLogin()
    }
    return Promise.reject(error)
})

export default http
