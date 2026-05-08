<template>
  <Layout>
    <div class="statistics">
      <div class="medical-card">
        <div class="medical-title">
          <i class="el-icon-data-analysis medical-icon"></i>
          数据统计
        </div>
        <el-row :gutter="20">
          <el-col :span="12">
            <div id="diseaseChart" style="width: 100%; height: 400px;"></div>
          </el-col>
          <el-col :span="12">
            <div id="followUpChart" style="width: 100%; height: 400px;"></div>
          </el-col>
        </el-row>
      </div>
    </div>
  </Layout>
</template>

<script>
/**
 * 统计页面：Statistics。
 */

import Layout from '@/components/Layout.vue'
import * as echarts from 'echarts'

export default {
  name: 'Statistics',
  components: {
    Layout
  },
  mounted() {
    this.initCharts()
  },
  methods: {
    // 初始化图表
    initCharts() {
      // 疾病类型分布图
      const diseaseChart = echarts.init(document.getElementById('diseaseChart'))
      diseaseChart.setOption({
        title: {
          text: '疾病类型分布',
          left: 'center'
        },
        tooltip: {
          trigger: 'item'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '疾病类型',
            type: 'pie',
            radius: '50%',
            data: [
              { value: 35, name: '高血压' },
              { value: 28, name: '糖尿病' },
              { value: 20, name: '冠心病' },
              { value: 12, name: '慢性肾病' },
              { value: 5, name: '其他' }
            ],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      })

      // 随访趋势图
      const followUpChart = echarts.init(document.getElementById('followUpChart'))
      followUpChart.setOption({
        title: {
          text: '随访趋势',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          data: ['1月', '2月', '3月', '4月', '5月', '6月']
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '随访次数',
            type: 'line',
            data: [120, 132, 101, 134, 90, 230],
            smooth: true,
            itemStyle: {
              color: '#2c7fbe'
            }
          }
        ]
      })
    }
  }
}
</script>

<style scoped>
.statistics {
  height: 100%;
}
</style>

