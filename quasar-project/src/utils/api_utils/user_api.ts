import axios from "axios";
import { baseUrl } from "../basic_url";
import { useUserStore } from "src/stores/userstore";
import { api } from "src/boot/axios";
import { refreshApi } from "src/boot/axios";
import qs from "qs";
import { useRouter } from "vue-router";

let userStore;
const url = baseUrl
axios.defaults.baseURL = url;
const router = useRouter()

export async function autoLogin(error: { status: number; message?: string }){
    if (error.status == 401){
        userStore = useUserStore()
        const loginData = {
            email : userStore.email,
            password :userStore.getDecodedPwd
        }
        const data = await  apiLogin(loginData)
        return Promise.resolve(data)
    }else {
        console.log(autoLogin.name, error?.message || "Unknown error")
    }
}
export async function apiGetUserProfile(email: string) {
    userStore = useUserStore()
    const res = await api.get(`/users/profile/${email}/`)
    if(res?.data){
        console.log("获取用户信息成功")
        return Promise.resolve(res.data)
    }else {
        console.log(apiGetUserProfile.name,"获取用户信息发生错误，服务端无响应")
        return null;
    }
}
async function apiCreateUser(user: { nickname: string; email: string; }) {
    userStore = useUserStore()
    const res = await api.post('users/create/',user)
    if(res){
        console.log("创建用户成功",user.nickname)
        return Promise.resolve(res?.data)
    }else {
        console.log(apiCreateUser.name, "创建用户发生错误，服务端无响应")
    }
}
export async function apiLogin(LoginData: { email: string; password: string; }){
    userStore = useUserStore()
    const res = await api.post('/users/login/', LoginData)
    if(res){
        console.log("登录成功")
        const data = res.data
        const { accessToken, refreshToken } = data
        userStore.setEmail(LoginData.email)
        userStore.setTokens('Bearer ' + accessToken, refreshToken)
        userStore.setLoginState(true)
        const roleData = await apiGetRole()
        userStore.setRole(roleData?.role)
        console.log("用户角色",roleData?.role)
        return Promise.resolve(res?.data)
    }else {
        userStore.setLoginState(false)
        console.log(apiLogin.name,"登录发生错误，服务端无响应")
    }
}
export async function apiRegister(registerData: { email: string; password: string; nickname: string; }) {
    userStore = useUserStore()
    const registerPayload = {
        email: registerData.email,
        password: registerData.password,
        nickName: registerData.nickname
    }

    const res = await api.post('/users/register/', registerPayload)
    if(res){
        console.log("注册成功")
        await apiLogin({email:registerData.email,password:registerData.password})
        return Promise.resolve(res?.data)
    }
}
export async function apiLogout() {
    userStore = useUserStore()
    try {
        const res = await api.post('/users/logout', {
            refreshToken: userStore.refreshToken
        })
        console.log("登出API调用成功")
        return Promise.resolve(res.data ? res.data : res?.statusText)
    } finally {
        userStore.setLoginState(false)
        userStore.clearTokens()
        userStore.setUserProfile({})
        console.log("本地数据已清理，登出完成")
    }
}
export async function apiModifyUserProfile(userdata: { nickName: string; email: string; avatar:string; }) {
    userStore = useUserStore()
    const res = await api.post('users/modify/',userdata)
    if(res){
        userStore.setNickName(userdata.nickName)
        userStore.setEmail(userdata.email)
        userStore.setAvatar(userdata.avatar)
        console.log("修改用户信息成功",res.data)
        return Promise.resolve(res?.data)
    }else {
        console.log(apiModifyUserProfile.name,"修改用户信息发生错误，服务端无响应")
    }
}
export async function apiGetRole(){
    userStore = useUserStore()
    const res = await api.get('users/role/')
    if(res){
        console.log("获取角色成功",res.data)
        return Promise.resolve(res?.data)
    }else {
        console.log(apiGetRole.name,"获取角色发生错误，服务端无响应")
    }
}
export async function apiGetUserNickName(uuid:string){
    const res = await api.get('users/nickname/'+uuid)
    if(res){
        console.log("获取用户昵称成功",res.data)
        return res.data
    }else {
        console.log(apiGetUserNickName.name,"获取用户昵称发生错误，服务端无响应")
    }
}
export async function apiGetUserRank(){
    const res = await api.get('/users/rank/')
    if(res){
        console.log("获取用户等级",res.data)
        return res.data
    }else {
        console.log(apiGetUserRank.name,"获取用户排名发生错误，服务端无响应")
    }
}

export async function apiVerifyToken() {
    userStore = useUserStore()
    const res = await api.get('/users/verify')
    if (res) {
        console.log('Token验证成功')
        return Promise.resolve(res?.data)
    } else {
        console.log(apiVerifyToken.name, 'Token验证发生错误，服务端无响应')
        return Promise.reject(new Error('Token验证失败'))
    }
}

export async function apiRefreshToken() {
    userStore = useUserStore()
    try {
        const res = await refreshApi.post('/users/refresh', {
          refreshToken: userStore.refreshToken
      })
        if (res) {
            const data = res.data.data
            const { accessToken, refreshToken } = data
            userStore.setAccessToken('Bearer ' + accessToken)
            userStore.setRefreshToken(refreshToken)
            const newToken = 'Bearer ' + accessToken
            api.defaults.headers.common.Authorization = newToken
            console.log('Token刷新成功')
            return Promise.resolve(data)
        } else {
            console.log(apiRefreshToken.name, 'Token刷新发生错误，服务端无响应')
            userStore.setLoginState(false)
            userStore.clearTokens()
            void router.push('/login')
            return Promise.reject(new Error('Token刷新失败'))
        }
    } catch {
        userStore.setLoginState(false)
        userStore.clearTokens()
        void router.push('/login')
        return Promise.reject(new Error('Token刷新失败'))
    }
}
