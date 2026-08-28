<template>
  <el-select
    :model-value="modelValue"
    :placeholder="placeholder"
    :clearable="clearable"
    :filterable="true"
    :allow-create="allowCreate"
    default-first-option
    :style="{ width: width }"
    @update:model-value="emit('update:modelValue', $event)"
    @change="emit('change', $event)"
  >
    <template v-if="showPrefix" #prefix>
      <el-icon><Location /></el-icon>
    </template>
    <el-option
      v-for="item in CITY_SELECT_OPTIONS"
      :key="item.value"
      :label="item.label"
      :value="item.value"
    />
  </el-select>
</template>

<script setup>
import { Location } from '@element-plus/icons-vue'
import { CITY_SELECT_OPTIONS } from '@/utils/cities'

defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  placeholder: {
    type: String,
    default: '选择城市'
  },
  clearable: {
    type: Boolean,
    default: true
  },
  /** 允许输入列表外的城市 */
  allowCreate: {
    type: Boolean,
    default: true
  },
  showPrefix: {
    type: Boolean,
    default: true
  },
  width: {
    type: String,
    default: '100%'
  }
})

const emit = defineEmits(['update:modelValue', 'change'])
</script>
