<script setup lang="ts">
import { ref, watch } from 'vue'
import type { AddressBookItem } from '../api/client'
import { metaCoinApi } from '../api/client'

const props = defineProps<{
  isConnected: boolean
  contractAddress: string
  addressBook: AddressBookItem[]
  prefillRecipient: string
  sendMetaCoin: (to: string, amount: string) => Promise<{
    txHash: string
    fromAddress: string
    toAddress: string
    amount: string
    gasUsed: number
    gasPriceGwei: string
    blockNumber: number
    status: string
  }>
  queryOnChain: (addr: string) => Promise<string>
}>()

const emit = defineEmits<{
  (e: 'transferred'): void
}>()

const toAddress = ref('')
const amount = ref('')
const remark = ref('')
const sending = ref(false)
const stepText = ref('')
const errorMsg = ref('')
const successTxHash = ref('')

// 任意地址余额查询状态
const queryAddress = ref('')
const querying = ref(false)
const queryResult = ref<{ address: string; balance: string; source: string } | null>(null)
const queryError = ref('')

watch(
  () => props.prefillRecipient,
  (val) => {
    if (val) toAddress.value = val
  }
)

function selectFromBook(e: Event) {
  const val = (e.target as HTMLSelectElement).value
  if (val) toAddress.value = val
}

async function handleTransfer() {
  errorMsg.value = ''
  successTxHash.value = ''

  if (!props.isConnected) {
    errorMsg.value = '请先点击右上角“连接 MetaMask”'
    return
  }
  const cleanTo = String(toAddress.value ?? '').trim()
  const cleanAmount = String(amount.value ?? '').trim()
  if (!cleanTo || !cleanAmount || Number(cleanAmount) <= 0) {
    errorMsg.value = '请填写有效的收款地址与大于 0 的转账金额'
    return
  }

  sending.value = true
  stepText.value = '1/3 正在唤起 MetaMask 等待私钥签名...'
  try {
    const receipt = await props.sendMetaCoin(cleanTo, cleanAmount)
    stepText.value = '2/3 交易已上链确认，正在同步记录至 Java 后端与 MySQL...'

    try {
      await metaCoinApi.recordTransaction({
        txHash: receipt.txHash,
        fromAddress: receipt.fromAddress,
        toAddress: receipt.toAddress,
        amount: receipt.amount,
        gasUsed: receipt.gasUsed,
        gasPriceGwei: receipt.gasPriceGwei,
        blockNumber: receipt.blockNumber,
        status: receipt.status,
        txType: 'TRANSFER',
        remark: remark.value.trim()
      })
      stepText.value = '3/3 转账成功，已写入链上账本并同步 MySQL！'
    } catch {
      stepText.value = '链上转账已确认（提示：Java 后端未启动，暂未写入 MySQL）'
    }

    successTxHash.value = receipt.txHash
    amount.value = ''
    remark.value = ''
    emit('transferred')
  } catch (err: unknown) {
    errorMsg.value = err instanceof Error ? err.message : '转账失败或已取消签名'
    stepText.value = ''
  } finally {
    sending.value = false
  }
}

async function handleQueryBalance() {
  queryError.value = ''
  queryResult.value = null
  const addr = queryAddress.value.trim()
  if (!addr) {
    queryError.value = '请输入要查询的以太坊地址'
    return
  }
  querying.value = true
  try {
    try {
      const bal = await props.queryOnChain(addr)
      queryResult.value = { address: addr, balance: bal, source: 'MetaMask / 以太坊链上实时读取' }
    } catch {
      const res = await metaCoinApi.getBalance(addr, props.contractAddress)
      queryResult.value = {
        address: res.address,
        balance: String(res.tokenBalance),
        source: res.fromChain ? 'Java Web3j 链上读取' : 'MySQL 缓存余额'
      }
    }
  } catch (err: unknown) {
    queryError.value = err instanceof Error ? err.message : '余额查询失败'
  } finally {
    querying.value = false
  }
}
</script>

<template>
  <div class="two-col">
    <!-- 左侧：ERC-20 转账表单 -->
    <div class="card">
      <h2 class="section-title">发起 MetaCoin 转账</h2>
      <p class="section-desc">
        通过 MetaMask 私钥签名调用合约 <code class="mono">transfer(to, amount)</code>，确认后自动同步交易哈希与备注至 MySQL。
      </p>

      <div class="form-group">
        <label class="label">快捷选择地址簿（可选）</label>
        <select class="select" @change="selectFromBook">
          <option value="">-- 从 MySQL 常用地址簿选择收款人 --</option>
          <option v-for="item in addressBook" :key="item.id" :value="item.walletAddress">
            {{ item.label }} ({{ item.walletAddress.slice(0, 10) }}...{{ item.walletAddress.slice(-6) }})
          </option>
        </select>
      </div>

      <div class="form-group">
        <label class="label">收款方以太坊地址</label>
        <input
          v-model="toAddress"
          class="input mono"
          type="text"
          placeholder="0x..."
        />
      </div>

      <div class="form-row">
        <div class="form-group">
          <label class="label">转账数量 (MTC)</label>
          <input
            v-model="amount"
            class="input"
            type="number"
            min="0"
            step="0.01"
            placeholder="例如：100"
          />
        </div>
        <div class="form-group">
          <label class="label">业务备注（存入 MySQL）</label>
          <input
            v-model="remark"
            class="input"
            type="text"
            placeholder="例如：实验测试转账"
          />
        </div>
      </div>

      <div v-if="stepText" class="notice notice-info">{{ stepText }}</div>
      <div v-if="errorMsg" class="notice notice-error">{{ errorMsg }}</div>
      <div v-if="successTxHash" class="notice notice-success">
        <div><strong>交易已确认！</strong></div>
        <div class="mono hash-line">TxHash: {{ successTxHash }}</div>
      </div>

      <button class="btn btn-primary submit-btn" :disabled="sending" @click="handleTransfer">
        {{ sending ? '交易处理中...' : '使用 MetaMask 签名并转账' }}
      </button>
    </div>

    <!-- 右侧：任意地址余额查询 -->
    <div class="card">
      <h2 class="section-title">链上余额即时查询</h2>
      <p class="section-desc">
        调用 ERC-20 只读方法 <code class="mono">balanceOf(address)</code> 查询任意账户的 MTC 余额（不消耗 Gas）。
      </p>

      <div class="form-group">
        <label class="label">目标以太坊地址</label>
        <input
          v-model="queryAddress"
          class="input mono"
          type="text"
          placeholder="输入 0x 开头的 42 位地址"
        />
      </div>

      <button class="btn btn-secondary" :disabled="querying" @click="handleQueryBalance">
        {{ querying ? '查询中...' : '查询链上余额' }}
      </button>

      <div v-if="queryError" class="notice notice-error" style="margin-top: 14px">
        {{ queryError }}
      </div>

      <div v-if="queryResult" class="query-box">
        <div class="query-box-label">查询结果（{{ queryResult.source }}）</div>
        <div class="query-box-balance">{{ queryResult.balance }} <span>MTC</span></div>
        <div class="mono query-box-addr">{{ queryResult.address }}</div>
      </div>

      <div class="tip-card">
        <div class="tip-title">答辩演示小贴士</div>
        <ul>
          <li>在 Ganache 中复制第 2 个账户地址作为收款方，发起一笔转账。</li>
          <li>点击顶部 <strong>添加到 MetaMask</strong> 后，可在 MetaMask 资产页直接看到 MTC 余额变化。</li>
          <li>转账完成后切换到「交易历史」，即可查看 MySQL 持久化的区块号、Gas 消耗与业务备注。</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<style scoped>
.two-col {
  display: grid;
  grid-template-columns: 1.25fr 1fr;
  gap: 20px;
}

@media (max-width: 900px) {
  .two-col {
    grid-template-columns: 1fr;
  }
}

.section-title {
  margin: 0 0 6px;
  font-size: 17px;
  font-weight: 600;
}

.section-desc {
  margin: 0 0 18px;
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.6;
}

.form-group {
  margin-bottom: 14px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1.2fr;
  gap: 12px;
}

.label {
  display: block;
  margin-bottom: 6px;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-primary);
}

.submit-btn {
  width: 100%;
  margin-top: 6px;
  padding: 11px 18px;
}

.notice {
  margin-bottom: 12px;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 13px;
  line-height: 1.5;
  word-break: break-all;
}

.notice-info {
  background: var(--accent-soft);
  color: var(--accent);
}

.notice-error {
  background: var(--danger-soft);
  color: var(--danger);
}

.notice-success {
  background: var(--success-soft);
  color: var(--success);
}

.hash-line {
  font-size: 12px;
  margin-top: 4px;
}

.query-box {
  margin-top: 18px;
  padding: 16px;
  border-radius: 14px;
  background: var(--bg-surface);
  border: 1px solid #d2e3fc;
}

.query-box-label {
  font-size: 12px;
  color: var(--text-secondary);
}

.query-box-balance {
  font-size: 28px;
  font-weight: 600;
  margin: 6px 0;
  color: var(--accent);
}

.query-box-balance span {
  font-size: 14px;
  color: var(--text-secondary);
}

.query-box-addr {
  font-size: 12px;
  color: var(--text-secondary);
  word-break: break-all;
}

.tip-card {
  margin-top: 20px;
  padding: 14px 16px;
  border-radius: 12px;
  background: var(--bg-pill);
  font-size: 13px;
  color: var(--text-secondary);
}

.tip-title {
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 6px;
}

.tip-card ul {
  margin: 0;
  padding-left: 18px;
  line-height: 1.7;
}
</style>
