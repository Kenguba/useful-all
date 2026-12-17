/* 通用通知（右上角 Notification）：全站统一出口，类型/时长口径收在此一处；
   配色走 App.vue 主题覆盖的 Notification 段（淡蓝信息色，三态各一份）。 */
export function showNotice(notification, { title, content, duration = 5000 } = {}) {
    if (!notification || !content) return
    notification.info({ title, content, duration })
}
