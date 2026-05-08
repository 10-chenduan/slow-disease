/**
 * 患者端：统一的「软性提醒」文案与筛选逻辑。
 * 中心弹窗仅供提示，不构成正式服药或训练完成记录。
 */

import moment from 'moment'

/** 硬性声明：不作为正式医嘱执行或任务闭环依据（须在各功能页反馈/上传） */
export const PATIENT_HINT_FOOTNOTE =
  '说明：以上为页面内温馨提示，不构成正式用药或训练记录；请在「用药提醒」页反馈服药状态，或在「康复训练」页上传训练照片作为完成依据。'

/**
 * @param {{ medicationName?: string, dueTime?: string }[]} openMedInstances
 */
export function pickMedicationHintItems(openMedInstances) {
  if (!openMedInstances || !openMedInstances.length) return []
  const now = Date.now()
  const twoHoursLater = now + 2 * 60 * 60 * 1000
  return openMedInstances
    .filter(i => i && i.dueTime && new Date(i.dueTime).getTime() <= twoHoursLater)
    .sort((a, b) => new Date(a.dueTime) - new Date(b.dueTime))
}

/**
 * @param tasks {Array} RehabTrainingTaskDTO 形态（含 trainingPhotoUrl、taskDate）
 */
export function pickRehabHintTasks(tasks) {
  if (!tasks || !tasks.length) return []
  const now = moment()
  return tasks
    .filter(t => t && !t.trainingPhotoUrl && !t.uploadLocked)
    .filter(t => {
      if (!t.taskDate) return false
      return moment(t.taskDate).isSameOrBefore(now.clone().add(2, 'days'), 'day')
    })
    .sort((a, b) => new Date(a.taskDate || 0) - new Date(b.taskDate || 0))
}

/** @returns {boolean} 本周期内是否已经展示过（已展示则为 true） */
export function alreadyHinted(storageKey) {
  if (!storageKey || typeof sessionStorage === 'undefined') return false
  return !!sessionStorage.getItem(storageKey)
}

export function markHinted(storageKey) {
  if (!storageKey || typeof sessionStorage === 'undefined') return
  sessionStorage.setItem(storageKey, '1')
}

/** 首页合并居中弹窗的 HTML（供 MessageBox.$alert dangerouslyUseHTMLString） */
export function buildCombinedCenterAlertHtml({ medItems, rehabTasks, getPlanLabel }) {
  const blocks = []
  if (medItems && medItems.length) {
    const inner = medItems
      .slice(0, 5)
      .map(i => {
        const nm = i.medicationName || '用药提醒'
        const t = i.dueTime ? moment(i.dueTime).format('YYYY-MM-DD HH:mm') : '-'
        return `• ${nm}（${t}）`
      })
      .join('<br/>')
    blocks.push(
      `<p><strong>用药提醒</strong>（临近时段或待反馈，共 ${medItems.length} 条）</p><p>${inner}</p>`
    )
  }
  if (rehabTasks && rehabTasks.length) {
    const inner = rehabTasks
      .slice(0, 5)
      .map(t => {
        const lab = typeof getPlanLabel === 'function' ? getPlanLabel(t) : t.planName || '康复训练'
        const d = t.taskDate ? moment(t.taskDate).format('YYYY-MM-DD') : '-'
        return `• ${lab}（${d}）`
      })
      .join('<br/>')
    blocks.push(
      `<p><strong>康复训练</strong>（近日待完成且未上传照片，共 ${rehabTasks.length} 条）</p><p>${inner}</p>`
    )
  }
  blocks.push(
    `<p style="font-size:12px;color:#909399;line-height:1.5;margin-top:12px;">${PATIENT_HINT_FOOTNOTE}</p>`
  )
  return blocks.join('')
}
