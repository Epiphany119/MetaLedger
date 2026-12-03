<template>
  <div class="lab-grid">
    <div class="card">
      <h2 class="section-title">1. ERC-20 标准核心接口（MetaCoin.sol）</h2>
      <ul class="detail-list">
        <li><code class="mono">balanceOf(address)</code>：只读查询任意地址持有的 MTC 余额，不消耗 Gas。</li>
        <li><code class="mono">transfer(to, amount)</code>：从调用者账户划转代币并抛出 <code class="mono">Transfer</code> 事件，钱包与区块浏览器依赖该事件索引流水。</li>
        <li><code class="mono">approve(spender, amount)</code> &amp; <code class="mono">transferFrom(from, to, amount)</code>：实现授权代扣机制，是 DEX、质押合约等生态协议互联的基础。</li>
      </ul>
    </div>

    <div class="card">
      <h2 class="section-title">2. 一笔代币转账的全生命周期</h2>
      <ol class="detail-list">
        <li><strong>构造交易</strong>：前端通过 ethers.js 编码 <code class="mono">transfer</code> 调用数据（Calldata）并估算 Gas Limit。</li>
        <li><strong>私钥签名</strong>：MetaMask 使用用户私钥对交易（含 Nonce、GasPrice、To、Data）做 ECDSA 签名。</li>
        <li><strong>进入交易池</strong>：签名交易经 JSON-RPC 广播至 Ganache 节点的 Mempool。</li>
        <li><strong>EVM 执行与出块</strong>：节点执行合约状态变更、扣除发送方 ETH 作为 Gas 费，将交易打包写入新区块。</li>
        <li><strong>回执与链下同步</strong>：前端拿到 Receipt（区块号、GasUsed），调用 Java 17 后端持久化至 MySQL。</li>
      </ol>
    </div>

    <div class="card">
      <h2 class="section-title">3. 通证（Token）与货币的本质区别</h2>
      <ul class="detail-list">
        <li><strong>发行主体与职能</strong>：法定货币由主权央行背书，承担普遍等价物与法偿职能；通证是运行在区块链上的可编程权益凭证，可代表积分、股权、使用权或投票权。</li>
        <li><strong>MetaCoin 价值支撑</strong>：本项目中的 MTC 属于教学与应用场景通证，其价值不来自法币信用，而取决于共识规则、总量供给约束（初始 100 万枚）以及配套业务场景中的可兑换权益。</li>
      </ul>
    </div>

    <div class="card">
      <h2 class="section-title">4. 安全防护（对比 The DAO 等经典漏洞）</h2>
      <ul class="detail-list">
        <li><strong>防重入攻击（Checks-Effects-Interactions）</strong>：The DAO 事故源于合约先向外部转账再更新内部余额；本项目 <code class="mono">_transfer</code> 严格先校验条件、再扣减余额、最后触发事件，杜绝状态重入窗口。</li>
        <li><strong>防整数溢出</strong>：采用 Solidity <code class="mono">^0.8.20</code> 原生算术溢出回滚机制，避免历史上的 BatchOverflow 等增发漏洞。</li>
        <li><strong>权限隔离与零地址拦截</strong>：增发接口 <code class="mono">mint</code> 受 <code class="mono">onlyOwner</code> 严格保护，同时禁止向 <code class="mono">address(0)</code> 转账。</li>
      </ul>
    </div>
  </div>
</template>

<style scoped>
.lab-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

@media (max-width: 860px) {
  .lab-grid {
    grid-template-columns: 1fr;
  }
}

.section-title {
  margin: 0 0 12px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.detail-list {
  margin: 0;
  padding-left: 18px;
  font-size: 13.5px;
  line-height: 1.75;
  color: var(--text-secondary);
}

.detail-list li {
  margin-bottom: 6px;
}

.detail-list code {
  background: var(--bg-pill);
  color: var(--accent);
  padding: 1px 6px;
  border-radius: 6px;
  font-size: 12.5px;
}
</style>
