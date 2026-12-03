<script setup lang="ts">
import type { TokenOverview } from '../api/client'

defineProps<{
  overview: TokenOverview | null
  tokenBalance: string
  ethBalance: string
  chainTotalSupply: string
  isConnected: boolean
}>()

function formatNumber(val: string | number | null | undefined) {
  const num = Number(val ?? 0)
  if (Number.isNaN(num)) return '0'
  return num.toLocaleString('zh-CN', { maximumFractionDigits: 4 })
}
</script>

<template>
  <section class="overview-grid">
    <div class="card stat-card stat-card-primary">
      <div class="stat-label">当前钱包 MTC 余额</div>
      <div class="stat-value">
        {{ isConnected ? formatNumber(tokenBalance) : '--' }}
        <span class="unit">MTC</span>
      </div>
      <div class="stat-sub">
        {{ isConnected ? `Gas 储备：${ethBalance} ETH` : '请先连接 MetaMask 钱包' }}
      </div>
    </div>

    <div class="card stat-card">
      <div class="stat-label">通证总发行量 (Total Supply)</div>
      <div class="stat-value">
        {{ formatNumber(Number(chainTotalSupply) > 0 ? chainTotalSupply : overview?.totalSupply) }}
        <span class="unit">MTC</span>
      </div>
      <div class="stat-sub">ERC-20 标准 · 精度 18 位</div>
    </div>

    <div class="card stat-card">
      <div class="stat-label">以太坊测试链状态</div>
      <div class="stat-value small-val">
        <span class="badge" :class="overview?.nodeConnected ? 'badge-success' : 'badge-warning'">
          {{ overview?.nodeConnected ? 'Ganache 节点在线' : '等待后端/节点连接' }}
        </span>
      </div>
      <div class="stat-sub">
        区块高度：{{ overview?.latestBlockNumber ?? '--' }} · Gas：{{ overview?.gasPriceGwei ?? 0 }} Gwei
      </div>
    </div>

    <div class="card stat-card">
      <div class="stat-label">MySQL 链下索引记录</div>
      <div class="stat-value">
        {{ overview?.recordedTxCount ?? 0 }}
        <span class="unit">笔交易</span>
      </div>
      <div class="stat-sub">已同步活跃地址：{{ overview?.trackedAccountCount ?? 0 }} 个</div>
    </div>
  </section>
</template>

<style scoped>
.overview-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

@media (max-width: 1024px) {
  .overview-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 600px) {
  .overview-grid {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-card-primary {
  background: var(--bg-surface);
  border-color: #d2e3fc;
}

.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
}

.stat-value {
  font-size: 26px;
  font-weight: 600;
  color: var(--text-primary);
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.stat-value.small-val {
  min-height: 36px;
  align-items: center;
}

.unit {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
}

.stat-sub {
  font-size: 12px;
  color: var(--text-secondary);
}
</style>
