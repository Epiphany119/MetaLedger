<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useWallet } from './composables/useWallet'
import { metaCoinApi, type AddressBookItem, type TokenOverview, type TokenTransactionItem } from './api/client'
import OverviewCards from './components/OverviewCards.vue'
import TransferPanel from './components/TransferPanel.vue'
import TransactionTable from './components/TransactionTable.vue'
import AddressBookPanel from './components/AddressBookPanel.vue'
import SecurityLabPanel from './components/SecurityLabPanel.vue'

const wallet = useWallet()

const activeTab = ref<'transfer' | 'history' | 'addressBook' | 'lab'>('transfer')
const contractInput = ref(wallet.contractAddress.value)
const toastMessage = ref('')
const prefillRecipient = ref('')

const overview = ref<TokenOverview | null>(null)
const transactions = ref<TokenTransactionItem[]>([])
const addressBook = ref<AddressBookItem[]>([])
const loadingTx = ref(false)

function showToast(msg: string) {
  toastMessage.value = msg
  setTimeout(() => {
    if (toastMessage.value === msg) toastMessage.value = ''
  }, 3600)
}

async function loadBackendData() {
  loadingTx.value = true
  try {
    const [ovRes, txRes, bookRes] = await Promise.allSettled([
      metaCoinApi.getOverview(wallet.contractAddress.value || undefined),
      metaCoinApi.listTransactions(),
      metaCoinApi.listAddressBook(wallet.account.value || undefined)
    ])

    if (ovRes.status === 'fulfilled') {
      overview.value = ovRes.value
      if (!wallet.contractAddress.value && ovRes.value.contractAddress) {
        wallet.setContractAddress(ovRes.value.contractAddress)
        contractInput.value = ovRes.value.contractAddress
      }
    }
    if (txRes.status === 'fulfilled') {
      transactions.value = txRes.value
    }
    if (bookRes.status === 'fulfilled') {
      addressBook.value = bookRes.value
    }
  } finally {
    loadingTx.value = false
  }
}

async function handleSaveContract() {
  wallet.setContractAddress(contractInput.value)
  await Promise.all([wallet.refreshChainBalances(), loadBackendData()])
  showToast('合约地址已更新并重新同步链上数据')
}

async function handleAddToMetaMask() {
  try {
    const ok = await wallet.addTokenToMetaMask()
    showToast(ok ? '已成功将 MetaCoin (MTC) 添加到 MetaMask！' : '已取消添加代币')
  } catch (err: unknown) {
    showToast(err instanceof Error ? err.message : '添加代币失败')
  }
}

async function handleTransferred() {
  await Promise.all([wallet.refreshChainBalances(), loadBackendData()])
}

function handleTransferTo(address: string) {
  prefillRecipient.value = address
  activeTab.value = 'transfer'
}

function shortAddr(addr: string) {
  if (!addr) return ''
  return `${addr.slice(0, 6)}...${addr.slice(-4)}`
}

onMounted(() => {
  loadBackendData()
})
</script>

<template>
  <div class="app-shell">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-inner">
        <div class="brand">
          <div class="brand-logo">M</div>
          <div>
            <div class="brand-title">MetaLedger</div>
            <div class="brand-sub">元账本 · 以太坊 MetaCoin (ERC-20) 全栈通证工作台</div>
          </div>
        </div>

        <div class="header-actions">
          <button
            v-if="wallet.isConnected.value"
            class="btn btn-outline"
            @click="handleAddToMetaMask"
          >
            + 添加 MTC 到 MetaMask
          </button>

          <button
            v-if="!wallet.isConnected.value"
            class="btn btn-primary"
            :disabled="wallet.connecting.value"
            @click="wallet.connectWallet()"
          >
            {{ wallet.connecting.value ? '连接中...' : '连接 MetaMask 钱包' }}
          </button>

          <div v-else class="wallet-pill">
            <span class="dot"></span>
            <span class="mono">{{ shortAddr(wallet.account.value) }}</span>
            <button class="disconnect-link" @click="wallet.disconnectWallet()">断开</button>
          </div>
        </div>
      </div>
    </header>

    <main class="container">
      <!-- 合约地址配置条 -->
      <div class="contract-bar">
        <span class="contract-label">MetaCoin 合约地址</span>
        <input
          v-model="contractInput"
          class="input mono contract-input"
          type="text"
          placeholder="运行 truffle migrate 后，粘贴部署输出的 0x 合约地址..."
        />
        <button class="btn btn-secondary" @click="handleSaveContract">应用地址</button>
      </div>

      <div v-if="wallet.walletError.value" class="alert-banner alert-danger">
        {{ wallet.walletError.value }}
      </div>
      <div v-if="toastMessage" class="alert-banner alert-info">
        {{ toastMessage }}
      </div>

      <!-- 概览统计卡片 -->
      <OverviewCards
        :overview="overview"
        :token-balance="wallet.tokenBalance.value"
        :eth-balance="wallet.ethBalance.value"
        :chain-total-supply="wallet.totalSupply.value"
        :is-connected="wallet.isConnected.value"
      />

      <!-- 导航标签胶囊 -->
      <nav class="tabs">
        <button
          class="tab-btn"
          :class="{ active: activeTab === 'transfer' }"
          @click="activeTab = 'transfer'"
        >
          转账与余额查询
        </button>
        <button
          class="tab-btn"
          :class="{ active: activeTab === 'history' }"
          @click="activeTab = 'history'"
        >
          交易历史 ({{ transactions.length }})
        </button>
        <button
          class="tab-btn"
          :class="{ active: activeTab === 'addressBook' }"
          @click="activeTab = 'addressBook'"
        >
          常用地址簿 ({{ addressBook.length }})
        </button>
        <button
          class="tab-btn"
          :class="{ active: activeTab === 'lab' }"
          @click="activeTab = 'lab'"
        >
          通证原理与安全对照
        </button>
      </nav>

      <!-- 主工作区 -->
      <TransferPanel
        v-if="activeTab === 'transfer'"
        :is-connected="wallet.isConnected.value"
        :contract-address="wallet.contractAddress.value"
        :address-book="addressBook"
        :prefill-recipient="prefillRecipient"
        :send-meta-coin="wallet.sendMetaCoin"
        :query-on-chain="wallet.queryAddressBalanceOnChain"
        @transferred="handleTransferred"
      />

      <TransactionTable
        v-else-if="activeTab === 'history'"
        :transactions="transactions"
        :current-account="wallet.account.value"
        :loading="loadingTx"
        @refresh="loadBackendData"
      />

      <AddressBookPanel
        v-else-if="activeTab === 'addressBook'"
        :items="addressBook"
        :current-account="wallet.account.value"
        @refresh="loadBackendData"
        @transfer-to="handleTransferTo"
      />

      <SecurityLabPanel v-else />
    </main>
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
  background: var(--bg-page);
}

.header {
  position: sticky;
  top: 0;
  z-index: 20;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--border-hairline);
}

.header-inner {
  max-width: 1180px;
  margin: 0 auto;
  padding: 14px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-logo {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  background: var(--accent);
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 18px;
}

.brand-title {
  font-size: 17px;
  font-weight: 600;
}

.brand-sub {
  font-size: 12px;
  color: var(--text-secondary);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.wallet-pill {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: var(--bg-pill);
  padding: 8px 14px;
  border-radius: var(--radius-pill);
  font-size: 13px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--success);
}

.disconnect-link {
  border: none;
  background: transparent;
  color: var(--text-secondary);
  cursor: pointer;
  font-size: 12px;
  padding: 0 4px;
}

.disconnect-link:hover {
  color: var(--danger);
}

.container {
  max-width: 1180px;
  margin: 0 auto;
  padding: 24px 24px 48px;
}

.contract-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  padding: 12px 16px;
  background: var(--bg-surface);
  border: 1px solid var(--border-hairline);
  border-radius: 14px;
  flex-wrap: wrap;
}

.contract-label {
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
}

.contract-input {
  flex: 1;
  min-width: 260px;
}

.alert-banner {
  margin-bottom: 16px;
  padding: 11px 16px;
  border-radius: 12px;
  font-size: 13.5px;
}

.alert-info {
  background: var(--accent-soft);
  color: var(--accent);
}

.alert-danger {
  background: var(--danger-soft);
  color: var(--danger);
}

.tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.tab-btn {
  border: none;
  background: var(--bg-pill);
  color: var(--text-secondary);
  padding: 9px 18px;
  border-radius: var(--radius-pill);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.15s ease;
}

.tab-btn:hover {
  background: var(--bg-pill-hover);
  color: var(--text-primary);
}

.tab-btn.active {
  background: var(--accent);
  color: #ffffff;
}
</style>
