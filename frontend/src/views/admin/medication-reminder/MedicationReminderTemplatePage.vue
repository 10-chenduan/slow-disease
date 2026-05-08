<template>
  <div class="medication-manage-page">
    <MedicationReminderGuide />
    <div class="medical-card tabs-card">
      <MedicationReminderTemplatePanel ref="templatePanel" />
    </div>
  </div>
</template>

<script>
import MedicationReminderGuide from './MedicationReminderGuide.vue'
import MedicationReminderTemplatePanel from './MedicationReminderTemplatePanel.vue'

export default {
  name: 'MedicationReminderTemplatePage',
  components: {
    MedicationReminderGuide,
    MedicationReminderTemplatePanel
  }
}
</script>

<style scoped>
.medication-manage-page {
  height: 100%;
  padding-bottom: 24px;
}

.medical-card {
  background: #fff;
  border-radius: 8px;
  border: 1px solid #b8d4f0;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.12);
  padding: 20px;
  margin-bottom: 20px;
}
</style>
