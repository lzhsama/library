
import { Notify } from 'quasar';

// 弹出失败信息
export function showFail(tag: string, msg: string) {
    console.error(`Fail at ${tag}: ${msg}`)
}

// 弹出警告信息（使用 Quasar Notify）
export function alertFail(tag: string, msg: string) {
    Notify.create({
        type: 'negative',
        message: msg,
        position: 'top',
        timeout: 3000
    });
}

// // 弹出成功信息
// export function alertSuccess(tag: string, msg: string) {
//     showToast.success(msg, {
//         title: tag,
//     })
// }

// 简单打印成功信息
export function showSuccess(tag: string, msg: string) {
    console.log(`Success at ${tag}: ${msg}`)
}
