import { ref, computed } from 'vue'
import { BrowserProvider, Contract, formatEther, formatUnits, isAddress, parseUnits } from 'ethers'
import { CONTRACT_STORAGE_KEY, METACOIN_ABI } from '../config/metacoinAbi'

declare global {
  interface Window {
    ethereum?: {
      request: (args: { method: string; params?: unknown[] | Record<string, unknown> }) => Promise<unknown>
      on?: (event: string, listener: (...args: unknown[]) => void) => void
      removeListener?: (event: string, listener: (...args: unknown[]) => void) => void
    }
  }
}

export function useWallet() {
  const account = ref<string>('')
  const chainId = ref<string>('')
  const ethBalance = ref<string>('0')
  const tokenBalance = ref<string>('0')
  const totalSupply = ref<string>('0')
  const contractOwner = ref<string>('')
  const contractAddress = ref<string>(localStorage.getItem(CONTRACT_STORAGE_KEY) || '')
  const connecting = ref(false)
  const walletError = ref('')

  const hasMetaMask = computed(() => typeof window !== 'undefined' && Boolean(window.ethereum))
  const isConnected = computed(() => Boolean(account.value))
  const isOwner = computed(
    () =>
      Boolean(account.value) &&
      Boolean(contractOwner.value) &&
      account.value.toLowerCase() === contractOwner.value.toLowerCase()
  )

  function setContractAddress(addr: string) {
    const trimmed = addr.trim()
    contractAddress.value = trimmed
    localStorage.setItem(CONTRACT_STORAGE_KEY, trimmed)
  }

  async function refreshChainBalances() {
    if (!window.ethereum || !account.value) return
    try {
      const provider = new BrowserProvider(window.ethereum)
      const network = await provider.getNetwork()
      chainId.value = network.chainId.toString()

      const ethWei = await provider.getBalance(account.value)
      ethBalance.value = Number(formatEther(ethWei)).toFixed(4)

      if (isAddress(contractAddress.value)) {
        const contract = new Contract(contractAddress.value, METACOIN_ABI, provider)
        const [bal, supply, ownerAddr] = await Promise.all([
          contract.balanceOf(account.value),
          contract.totalSupply(),
          contract.owner().catch(() => '')
        ])
        tokenBalance.value = formatUnits(bal, 18)
        totalSupply.value = formatUnits(supply, 18)
        contractOwner.value = ownerAddr || ''
      }
    } catch (err) {
      console.warn('刷新链上余额失败:', err)
    }
  }

  async function connectWallet() {
    walletError.value = ''
    if (!window.ethereum) {
      walletError.value = '未检测到 MetaMask 插件，请先在浏览器中安装 MetaMask 扩展程序。'
      return
    }
    connecting.value = true
    try {
      const accounts = (await window.ethereum.request({
        method: 'eth_requestAccounts'
      })) as string[]
      if (accounts && accounts.length > 0) {
        account.value = accounts[0]
        await refreshChainBalances()
      }
      window.ethereum.on?.('accountsChanged', async (accs: unknown) => {
        const list = accs as string[]
        account.value = list?.[0] || ''
        if (account.value) {
          await refreshChainBalances()
        } else {
          tokenBalance.value = '0'
          ethBalance.value = '0'
        }
      })
      window.ethereum.on?.('chainChanged', async () => {
        await refreshChainBalances()
      })
    } catch (err: unknown) {
      walletError.value = err instanceof Error ? err.message : '连接 MetaMask 失败'
    } finally {
      connecting.value = false
    }
  }

  function disconnectWallet() {
    account.value = ''
    tokenBalance.value = '0'
    ethBalance.value = '0'
  }

  async function addTokenToMetaMask(): Promise<boolean> {
    if (!window.ethereum) {
      throw new Error('请先安装并连接 MetaMask')
    }
    if (!isAddress(contractAddress.value)) {
      throw new Error('请先在顶部输入有效的 MetaCoin 合约地址')
    }
    const added = await window.ethereum.request({
      method: 'wallet_watchAsset',
      params: {
        type: 'ERC20',
        options: {
          address: contractAddress.value,
          symbol: 'MTC',
          decimals: 18
        }
      }
    })
    return Boolean(added)
  }

  async function queryAddressBalanceOnChain(targetAddress: string): Promise<string> {
    if (!window.ethereum) {
      throw new Error('未检测到 MetaMask')
    }
    if (!isAddress(contractAddress.value)) {
      throw new Error('请先配置有效的 MetaCoin 合约地址')
    }
    if (!isAddress(targetAddress)) {
      throw new Error('请输入合法的以太坊地址')
    }
    const provider = new BrowserProvider(window.ethereum)
    const contract = new Contract(contractAddress.value, METACOIN_ABI, provider)
    const bal = await contract.balanceOf(targetAddress)
    return formatUnits(bal, 18)
  }

  async function sendMetaCoin(to: string, amountStr: string) {
    if (!window.ethereum || !account.value) {
      throw new Error('请先连接 MetaMask 钱包')
    }
    if (!isAddress(contractAddress.value)) {
      throw new Error('请先在顶部配置部署后的 MetaCoin 合约地址')
    }
    if (!isAddress(to)) {
      throw new Error('收款地址格式不正确')
    }

    const provider = new BrowserProvider(window.ethereum)
    const signer = await provider.getSigner()
    const contract = new Contract(contractAddress.value, METACOIN_ABI, signer)
    const amountWei = parseUnits(amountStr, 18)

    const tx = await contract.transfer(to, amountWei)
    const receipt = await tx.wait()

    const gasPriceWei = receipt?.gasPrice ?? tx.gasPrice ?? 0n
    const gasPriceGwei = Number(formatUnits(gasPriceWei, 'gwei')).toFixed(4)

    await refreshChainBalances()

    return {
      txHash: tx.hash as string,
      fromAddress: account.value,
      toAddress: to,
      amount: amountStr,
      gasUsed: Number(receipt?.gasUsed ?? 0n),
      gasPriceGwei,
      blockNumber: Number(receipt?.blockNumber ?? 0),
      status: receipt?.status === 1 ? 'CONFIRMED' : 'FAILED'
    }
  }

  return {
    account,
    chainId,
    ethBalance,
    tokenBalance,
    totalSupply,
    contractOwner,
    contractAddress,
    connecting,
    walletError,
    hasMetaMask,
    isConnected,
    isOwner,
    setContractAddress,
    connectWallet,
    disconnectWallet,
    refreshChainBalances,
    addTokenToMetaMask,
    queryAddressBalanceOnChain,
    sendMetaCoin
  }
}
