// src/stores/user.ts
import { defineStore } from 'pinia'
import CryptoJS from 'crypto-js'
const KEY = "df82ea4d2230"
function encryptText(text:string){
    return CryptoJS.AES.encrypt(text,KEY).toString();
}
function decryptText(encoded_text:string){
    const bytes = CryptoJS.AES.decrypt(encoded_text,KEY);
    return bytes.toString(CryptoJS.enc.Utf8);
}
function encryptObject(object:object){
    return CryptoJS.AES.encrypt(JSON.stringify(object),KEY).toString();
}
function decryptObject(encoded_object:string){
    const bytes = CryptoJS.AES.decrypt(encoded_object,KEY);
    return JSON.parse(bytes.toString(CryptoJS.enc.Utf8));
}
export const useUserStore = defineStore('user', {
    state:()=>{
        return{
            user: {} as Record<string, unknown>,
            email:'',
            avatar:'',
            accessToken:'',  // 访问令牌
            refreshToken:'', // 刷新令牌
            uuid:'',
            score:0.0,
            lateTimes:0,
            absenceTimes:0,
            attendTimes:0,
            reservationTimes:0,
            createTime:'',
            isLogin:false,
            nickname:'',
            passWord:'',
            tabValue:1,
            role: "REGISTERED",
            isInitialized: false, // 添加初始化状态标志
        }
    },
    getters:{
        getDecodedPwd(): string {
            return decryptText(this.passWord)
        },
        getActiveTab: (state) => state.tabValue,
    },
    actions:{
        setUserProfile(userDetail: Record<string, unknown> | null | undefined) {
            // 添加空值检查，防止访问 undefined 对象的属性
            if (!userDetail) {
                console.warn('setUserProfile received null or undefined userDetail');
                return;
            }

            this.email = (userDetail.email as string) ?? "";
            this.nickname = (userDetail.nickName as string) ?? ""; // 修正字段名从 nickname 改为 nickName
            this.uuid = (userDetail.uuid as string) ?? "";
            this.role = (userDetail.role as string) ?? "REGISTERED"; // 设置默认角色为 "REGISTERED"
            this.score = (userDetail.score as number) ?? 0.0;
            this.lateTimes = (userDetail.lateTimes as number) ?? 0;
            this.absenceTimes = (userDetail.absenceTimes as number) ?? 0;
            this.attendTimes = (userDetail.attendTimes as number) ?? 0;
            this.reservationTimes = (userDetail.reservationTimes as number) ?? 0;
            this.avatar = (userDetail.avatar as string) ?? "";
            this.uuid = (userDetail.uuid as string) ?? "";
            this.score = (userDetail.score as number) ?? 0.0;
            this.createTime = (userDetail.createTime as string) ?? "";
        },
        setUserId(user_id:string){
            this.uuid = user_id;
        } ,
        setAvatar(avatar:string){
            this.avatar = avatar;
        },
        setUser(userData: Record<string, unknown>) { // 将 any 改为 Record<string, unknown>
            this.user = userData;
          },
        setAccessToken(token:string){
            this.accessToken = token;
        },
        setRefreshToken(token:string){
            this.refreshToken = token;
        },
         setTokens(accessToken: string, refreshToken: string) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            // 设置登录状态
            this.setLoginState(true);
        },
        setLoginState(isLogin:boolean){
            this.isLogin = isLogin;
        },
        setNickName(nickName:string){
            this.nickname = nickName;
        },
        setPassWord(pwd:string){
            this.passWord = encryptText(pwd)
        },
         setActiveTab(activeTab:number) {
             this.tabValue = activeTab;
         },
         setRole(role:string) {
             this.role = role; // 设置用户角色
         },
         setEmail(email:string) {
             this.email = email; // 设置用户邮箱
         },
         setInitialized(initialized: boolean) {
             this.isInitialized = initialized; // 设置初始化状态
         },
         reset() {
             this.$reset(); // 使用 Pinia 提供的 $reset 方法重置状态
             localStorage.removeItem("userState"); // 清除持久化存储
         },
         clearTokens() {
             this.accessToken = '';
             this.refreshToken = '';
         },
     },
     persist:{
        serializer:{
            serialize:(state)=>encryptObject(state),
            deserialize:(data)=>decryptObject(data)
        }
    },
})
