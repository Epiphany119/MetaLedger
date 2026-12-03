import axios from 'axios'

export interface ApiResult<T> {
  code: number
  message: string
  data: T
}

export interface TokenOverview {
  tokenName: string
  tokenSymbol: string
  decimals: number
  contractAddress: string
  rpcUrl: string
  nodeConnected: boolean
  chainId: number | null
  latestBlockNumber: number | null
  gasPriceGwei: number
  totalSupply: number
  recordedTxCount: number
  trackedAccountCount: number
}

export interface BalanceInfo {
  address: string
  contractAddress: string
  tokenBalance: number
  tokenBalanceWei: string
  ethBalance: number
  fromChain: boolean
}

export interface TokenTransactionItem {
  id?: number
  txHash: string
  fromAddress: string
  toAddress: string
  amount: number | string
  gasUsed: number
  gasPriceGwei: number | string
  blockNumber: number
  status: string
  txType: string
  remark?: string
  createdAt?: string
}

export interface AddressBookItem {
  id: number
  ownerAddress: string
  label: string
  walletAddress: string
  note: string
  createdAt: string
}

const http = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export const metaCoinApi = {
  async getOverview(contractAddress?: string): Promise<TokenOverview> {
    const res = await http.get<ApiResult<TokenOverview>>('/token/overview', {
      params: contractAddress ? { contractAddress } : undefined
    })
    return res.data.data
  },

  async getBalance(address: string, contractAddress?: string): Promise<BalanceInfo> {
    const res = await http.get<ApiResult<BalanceInfo>>(`/token/balance/${address}`, {
      params: contractAddress ? { contractAddress } : undefined
    })
    return res.data.data
  },

  async recordTransaction(payload: TokenTransactionItem): Promise<TokenTransactionItem> {
    const res = await http.post<ApiResult<TokenTransactionItem>>('/transactions', payload)
    return res.data.data
  },

  async listTransactions(params?: {
    address?: string
    txType?: string
    keyword?: string
  }): Promise<TokenTransactionItem[]> {
    const res = await http.get<ApiResult<TokenTransactionItem[]>>('/transactions', { params })
    return res.data.data
  },

  async listAddressBook(ownerAddress?: string): Promise<AddressBookItem[]> {
    const res = await http.get<ApiResult<AddressBookItem[]>>('/address-book', {
      params: ownerAddress ? { ownerAddress } : undefined
    })
    return res.data.data
  },

  async addAddressBook(payload: {
    ownerAddress?: string
    label: string
    walletAddress: string
    note?: string
  }): Promise<AddressBookItem> {
    const res = await http.post<ApiResult<AddressBookItem>>('/address-book', payload)
    return res.data.data
  },

  async deleteAddressBook(id: number): Promise<void> {
    await http.delete(`/address-book/${id}`)
  }
}
