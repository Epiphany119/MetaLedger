<script setup lang="ts">
import { ref, computed } from 'vue'
import type { TokenTransactionItem } from '../api/client'

const props = defineProps<{
  transactions: TokenTransactionItem[]
  currentAccount: string
  loading: boolean
}>()

const emit = defineEmits<{
  (e: 'refresh'): void
}>()

const keyword = ref('')
const onlyMine = ref(false)

const filteredList = computed(() => {
  return props.transactions.filter((tx) => {
    if (onlyMine.value && props.currentAccount) {
      const me = props.currentAccount.toLowerCase()
      if (tx.fromAddress.toLowerCase() !== me && tx.toAddress.toLowerCase() !== me) {
        return false
      }
    }
    if (keyword.value.trim()) {
      const kw = keyword.value.trim().toLowerCase()
      const hit =
        tx.txHash.toLowerCase().includes(kw) ||
        tx.fromAddress.toLowerCase().includes(kw) ||
        tx.toAddress.toLowerCase().includes(kw) ||
        (tx.remark || '').toLowerCase().includes(kw)
      if (!hit) return false
    }
    return true
  })
})

function shortAddr(addr: string) {
  if (!addr || addr.length < 12) return addr
  return `${addr.slice(0, 8)}...${addr.slice(-6)}`
}

function formatTime(t?: string) {
  if (!t) return '--'
  return t.replace('T', ' ').slice(0, 19)
}
</script>

<template>
  <div class="card">
    <div class="toolbar">
      <div>
        <h2 class="section-title">链上交易流水（MySQL 索引）</h2>
        <p class="section-desc">记录每笔 MetaCoin 交易的哈希、区块高度、Gas 消耗与链下备注。</p>
      </div>
      <div class="toolbar-actions">
        <input
          v-model="keyword"
          class="input search-input"
          type="text"
          placeholder="搜索交易哈希 / 地址 / 备注..."
        />
        <label class="checkbox-pill">
          <input v-model="onlyMine" type="checkbox" />
          仅看当前钱包
        </label>
        <button class="btn btn-secondary" :disabled="loading" @click="emit('refresh')">
          {{ loading ? '刷新中...' : '刷新列表' }}
        </button>
      </div>
    </div>

    <div v-if="filteredList.length === 0" class="empty-state">
      暂无交易记录。在「转账工作台」发起一笔 MetaCoin 转账后，将自动同步显示在这里。
    </div>

    <div v-else class="table-wrap">
      <table class="tx-table">
        <thead>
          <tr>
            <th>交易哈希</th>
            <th>发送方 → 接收方</th>
            <th>数量 (MTC)</th>
            <th>区块 / Gas</th>
            <th>状态</th>
            <th>备注</th>
            <th>时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="tx in filteredList" :key="tx.txHash">
            <td class="mono" :title="tx.txHash">{{ shortAddr(tx.txHash) }}</td>
            <td class="mono">
              <div :title="tx.fromAddress">From: {{ shortAddr(tx.fromAddress) }}</div>
              <div class="to-line" :title="tx.toAddress">To: {{ shortAddr(tx.toAddress) }}</div>
            </td>
            <td class="amount-cell">{{ Number(tx.amount).toLocaleString('zh-CN', { maximumFractionDigits: 4 }) }}</td>
            <td>
              <div>#{{ tx.blockNumber }}</div>
              <div class="sub-text">{{ tx.gasUsed }} Gas</div>
            </td>
            <td>
              <span
                class="badge"
                :class="tx.status === 'CONFIRMED' ? 'badge-success' : 'badge-danger'"
              >
                {{ tx.status === 'CONFIRMED' ? '已确认' : tx.status }}
              </span>
            </td>
            <td>{{ tx.remark || '—' }}</td>
            <td class="sub-text">{{ formatTime(tx.createdAt) }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.section-title {
  margin: 0 0 4px;
  font-size: 17px;
  font-weight: 600;
}

.section-desc {
  margin: 0;
  font-size: 13px;
  color: var(--text-secondary);
}

.toolbar-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.search-input {
  width: 240px;
}

.checkbox-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: var(--bg-pill);
  padding: 8px 14px;
  border-radius: var(--radius-pill);
  font-size: 13px;
  cursor: pointer;
}

.empty-state {
  padding: 40px 16px;
  text-align: center;
  color: var(--text-secondary);
  background: var(--bg-surface);
  border-radius: 12px;
  font-size: 14px;
}

.table-wrap {
  overflow-x: auto;
}

.tx-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.tx-table th,
.tx-table td {
  text-align: left;
  padding: 12px 10px;
  border-bottom: 1px solid var(--border-hairline);
}

.tx-table th {
  color: var(--text-secondary);
  font-weight: 500;
  background: var(--bg-surface);
}

.to-line {
  color: var(--text-secondary);
  margin-top: 2px;
}

.amount-cell {
  font-weight: 600;
  color: var(--accent);
}

.sub-text {
  font-size: 12px;
  color: var(--text-secondary);
}
</style>
