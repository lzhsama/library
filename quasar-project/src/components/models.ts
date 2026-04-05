import { ListFormat } from "typescript";

export interface Todo {
  id: number;
  content: string;
}

export interface Meta {
  totalCount: number;
}
// 定义 seat 的类型接口
export interface Seat {
  id: number; // 座位 ID
  code: string; // 座位号
  status: string; // 座位状态
  studyRoomId: number; // 所属房间
  disableReason: string; // 禁用原因
}
// 定义文件对象的类型
export interface UploadedFile extends File {
  __status: string;
  __uploaded: number;
  __progress: number;
}
export interface Reservation {
  id: number;
  seat: {
    id: number;
    code: string;
    studyRoomId: number;
    disabledReason?: string | null;
  };
  user:{
    nickName: string;
    email: string;
    avatar: string;
    uuid: string;
  }
  startTime: string;
  endTime: string;
  createTime: string;
  status: string;
}
export interface Announcement{
  id: number;
  title: string;
  content: string;
  ownerId: string;
  createTime: string;
}
export interface Room {
  id: number;
  name: string;
  location: string;
  capacity: number;
  isAvailable: boolean;
  seats: Seat[];
}
export interface SeatShow {
  id:number;
  code: string;
  statusInfo:{
      status:string;
      startTime:string;
      endTime:string;
      user:{
          nickname:string;
          email:string;
      }
  }[]
  user:{
     nickname:string;
      email:string
  }
}
export interface RoomShow{
  id: number;
  name: string;
  location: string;
  capacity: number;
  isActive: boolean;
  seats: SeatShow[];
}
export interface ReportImage{
  id: number;
  url: string;
  reportId: number;
  reporterId: string;
  createTime: string;
}
export interface Report {
  id: number;
  reporter:{
    nickname: string;
    uuid: string;
  }
  reportedId:string,
  reportedNickname:string
  description: string;
  roomId: number;
  seat:Seat;
  reportImages: ReportImage[];
  createTime: string;
  status: string;
}
export interface Block {
  id: number
  seat: Seat
  reason: string
  createTime: string
  status: string
}
export interface UsageByDate{
  roomId:number
  roomName:string
  reservedSlots:number
  totalSlots:number
}
export interface UsageTrendByDate{
  date:string,
  rate:number
}
export type RoomUsageMap = Record<string, number>
export type TimeSlotUsageData = Record<string, RoomUsageMap>
export interface RevervationRanking{
  userId: string;
  nickname: string;
  email: string;
  total:number;
  completed:number;
  absent:number;
  late:number;
  active:number;
}

// 签到位置数据接口
export interface SignInLocationData {
  userLatitude: number;
  userLongitude: number;
  accuracy?: number;
  provider?: string;
}
