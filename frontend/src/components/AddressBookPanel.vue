<script setup lang="ts">
import { ref } from 'vue'
import type { AddressBookItem } from '../api/client'
import { metaCoinApi } from '../api/client'

const props = defineProps<{
  items: AddressBookItem[]
  currentAccount: string
}>()

const emit = defineEmits<{
  (e: 'refresh'): void
  (e: 'transferTo', address: string): void
}>()

const label = ref('')
const walletAddress = ref('')
const note = ref('')
const saving = ref(false)
const errText = ref('')

async function handleAdd() {
  errText.value = ''
  if (!label.value.trim() || !walletAddress.value.trim()) {
    errText.value = '请填写别名与以太坊地址'
    return
  }
  saving.value = true
  try {
    await metaCoinApi.addAddressBook({
      ownerAddress: props.currentAccount || 'GLOBAL',
      label: label.value.trim(),
      walletAddress: walletAddress.value.trim(),
      note: note.value.trim()
    })
    label.value = ''
    walletAddress.value = ''
    note.value = ''
    emit('refresh')
  } catch (err: unknown) {
    errText.value = err instanceof Error ? err.message : '保存失败（请确认后端服务与 MySQL 已启动）'
  } finally {
    saving.value = false
  }
}

async function handleDelete(id: number) {
  try {
    await metaCoinApi.deleteAddressBook(id)
    emit('refresh')
  } catch (err: unknown) {
    errText.value = err instanceof Error ? err.message : '删除失败'
  }
}
</script>

<template>
  <div class="book-grid">
    <div class="card">
      <h2 class="section-title">新增常用地址</h2>
      <p class="section-desc">将 Ganache 测试账户或同学的钱包地址存入 MySQL，方便转账时一键选取。</p>

      <div class="form-group">
        <label class="label">地址别名</label>
        <input v-model="label" class="input" type="text" placeholder="例如：Ganache 账户 2 / 组员钱包" />
      </div>

      <div class="form-group">
        <label class="label">以太坊地址</label>
        <input v-model="walletAddress" class="input mono" type="text" placeholder="0x..." />
      </div>

      <div class="form-group">
        <label class="label">备注（可选）</label>
        <input v-model="note" class="input" type="text" placeholder="用途说明" />
      </div>

      <div v-if="errText" class="err-box">{{ errText }}</div>

      <button class="btn btn-primary" :disabled="saving" @click="handleAdd">
        {{ saving ? '保存中...' : '保存到地址簿' }}
      </button>
    </div>

    <div class="card">
      <h2 class="section-title">已保存地址（{{ items.length }}）</h2>
      <div v-if="items.length === 0" class="empty">暂无保存的地址</div>
      <div v-else class="book-list">
        <div v-for="item in items" :key="item.id" class="book-item">
          <div class="book-info">
            <div class="book-label">
              {{ item.label }}
              <span v-if="item.ownerAddress === 'GLOBAL'" class="badge badge-neutral">公共</span>
            </div>
            <div class="mono book-addr">{{ item.walletAddress }}</div>
            <div v-if="item.note" class="book-note">{{ item.note }}</div>
          </div>
          <div class="book-actions">
            <button class="btn btn-secondary" @click="emit('transferTo', item.walletAddress)">
              向TA转账
            </button>
            <button class="btn btn-danger-ghost" @click="handleDelete(item.id)">删除</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.book-grid {
  display: grid;
  grid-template-columns: 1fr 1.4fr;
  gap: 20px;
}

@media (max-width: 900px) {
  .book-grid {
    grid-template-columns: 1fr;
  }
}

.section-title {
  margin: 0 0 6px;
  font-size: 17px;
  font-weight: 600;
}

.section-desc {
  margin: 0 0 16px;
  font-size: 13px;
  color: var(--text-secondary);
}

.form-group {
  margin-bottom: 14px;
}

.label {
  display: block;
  margin-bottom: 6px;
  font-size: 13px;
  font-weight: 500;
}

.err-box {
  margin-bottom: 12px;
  padding: 10px 12px;
  border-radius: 10px;
  background: var(--danger-soft);
  color: var(--danger);
  font-size: 13px;
}

.empty {
  padding: 32px;
  text-align: center;
  color: var(--text-secondary);
  background: var(--bg-surface);
  border-radius: 12px;
}

.book-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.book-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 14px;
  border: 1px solid var(--border-hairline);
  border-radius: 12px;
  background: var(--bg-surface);
}

.book-label {
  font-weight: 600;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.book-addr {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
  word-break: break-all;
}

.book-note {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 2px;
}

.book-actions {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
}
</style>
