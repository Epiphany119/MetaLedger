# MetaLedger（元账本）— 以太坊 MetaCoin 基础通证系统需求分析文档

> **课程名称**：区块链技术（课程代码：21110062）  
> **所属院校**：广东财经大学（2026-2027 学年第 1 学期）  
> **技术栈**：Solidity (ERC-20) + Truffle & Ganache + MetaMask + Java 17 (Spring Boot 3 + Web3j) + Vue 3 + MySQL 8.0  
> **文档版本**：v1.0  

---

## 1. 项目背景与建设目标

### 1.1 项目背景
随着以太坊智能合约生态的发展，遵循 **ERC-20** 同质化代币标准的数字通证（Token）已成为去中心化金融、社区激励与企业积分等场景的基础设施。传统的中心化账本系统依赖单一机构背书，存在数据易被篡改、对账成本高、账目不透明等问题；而纯链上应用又面临历史交易检索效率低、无法附带链下业务备注、用户地址难以记忆等体验短板。

本项目围绕《区块链技术》课程“项目一：MetaCoin（以太坊基础通证）”实践要求，构建一套**链上资产确权 + 链下业务增强**的全栈去中心化通证管理系统：
- **链上层**：基于以太坊本地私有链（Ganache）与 Truffle 框架，部署完全符合 ERC-20 标准的 `MetaCoin (MTC)` 智能合约，实现去中心化的代币发行、余额存储、转账与授权机制。
- **钱包层**：通过 MetaMask 浏览器钱包管理私钥、签署交易，并支持一键将 `MetaCoin` 代币导入 MetaMask 资产列表。
- **链下服务层**：基于 Java 17、Spring Boot 3、Web3j 与 MySQL 8.0，实现链上交易流水同步与持久化、转账业务备注记录、常用收款地址簿管理、账户统计及节点状态监控。
- **前端展示层**：基于 Vue 3 + TypeScript + ethers.js，提供现代简洁的 Web 操作台，覆盖资产总览、代币转账、交易历史追踪、地址簿管理及通证原理与安全对照视图。

### 1.2 核心目标
1. **完成基础通证闭环**：在本地以太坊测试链上成功编译、部署并运行 ERC-20 标准合约 `MetaCoin`。
2. **实现 MetaMask 真实交互**：支持前端连接 MetaMask、一键导入自定义代币至钱包、发起并确认链上转账交易。
3. **打通全栈链上链下协同**：通过 Java 17 + MySQL 弥补纯链上查询与业务标注短板，形成完整的工程级应用架构。
4. **支撑课程论文深度分析**：系统设计与文档直接映射课程报告所需的 4 大核心板块（ERC-20 接口解析、交易全生命周期流程、通证与货币本质对比、经典智能合约安全漏洞防护）。

---

## 2. 用户角色与业务场景

| 角色 | 身份说明 | 核心诉求 |
| :--- | :--- | :--- |
| **合约部署者 / 发行方（Owner）** | 初始部署 `MetaCoin` 合约的以太坊账户（Ganache 账户 0） | 持有初始发行总量、向测试用户分发初始通证、监控全网流通总量与交易动态 |
| **普通通证持有者（User）** | 连接 MetaMask 钱包的以太坊账户 | 查询自身及任意地址的 MTC 余额、向他人发起转账、在 MetaMask 中查看资产、检索历史转账记录与备注、维护常用收款地址簿 |

---

## 3. 功能需求详细说明

### 3.1 智能合约模块（Solidity / ERC-20）
| 功能编号 | 功能名称 | 详细需求描述 |
| :--- | :--- | :--- |
| SC-01 | 代币元数据定义 | 定义代币名称 `MetaCoin`、符号 `MTC`、精度 `18`（兼容 MetaMask 标准显示）及初始总发行量（如 `1,000,000 MTC`）。 |
| SC-02 | 余额与总量查询 | 实现 ERC-20 标准只读函数 `totalSupply()`、`balanceOf(address account)`、`allowance(address owner, address spender)`。 |
| SC-03 | 直接转账功能 | 实现 `transfer(address to, uint256 amount)`，校验目标地址非零、发送方余额充足，遵循 Checks-Effects-Interactions 模式更新账本并触发 `Transfer` 事件。 |
| SC-04 | 授权与代扣功能 | 实现 `approve(address spender, uint256 amount)` 与 `transferFrom(address from, address to, uint256 amount)`，触发 `Approval` 和 `Transfer` 事件。 |
| SC-05 | 发行方增发与销毁 | 提供受 `onlyOwner` 保护的 `mint(address to, uint256 amount)` 增发接口与持有者自愿销毁接口 `burn(uint256 amount)`，便于课程演示与通证经济讨论。 |
| SC-06 | 安全防护机制 | 使用 Solidity `^0.8.20` 内置算术溢出检查、零地址校验、先改状态后触发交互的防重入设计，规避类似 The DAO 与整型溢出等历史漏洞。 |

### 3.2 后端服务模块（Java 17 + Spring Boot 3 + Web3j + MySQL）
| 功能编号 | 功能名称 | 详细需求描述 |
| :--- | :--- | :--- |
| BE-01 | 区块链状态与通证概览 | 通过 Web3j 连接 Ganache RPC，实时获取链 ID、最新区块高度、当前 Gas Price、合约地址及链上 `totalSupply`；结合 MySQL 统计累计记录交易数与活跃地址数。 |
| BE-02 | 链上余额查询 | 提供 `GET /api/token/balance/{address}` 接口，通过 Web3j 调用合约 `balanceOf` 返回精确余额（Wei 与可读 MTC 单位），并同步更新本地账户缓存。 |
| BE-03 | 交易记录持久化与查询 | 前端通过 MetaMask 确认链上交易后，将 `txHash`、发送方、接收方、金额、Gas 消耗、区块号、交易状态及链下备注上报后端写入 MySQL；支持按地址、方向（转出/转入）、关键词筛选与分页查询。 |
| BE-04 | 常用地址簿管理 | 提供收款地址的新增、编辑、删除与列表查询接口（存入 MySQL `address_book`），解决 42 位十六进制以太坊地址难以记忆的问题。 |
| BE-05 | 统一异常处理与参数校验 | 对非法以太坊地址格式（非 `0x` + 40 位十六进制）、负数金额、数据库或 RPC 连接异常进行统一拦截，返回标准 JSON 响应结构。 |

### 3.3 前端交互模块（Vue 3 + TypeScript + ethers.js）
| 功能编号 | 功能名称 | 详细需求描述 |
| :--- | :--- | :--- |
| FE-01 | MetaMask 钱包连接与资产导入 | 支持一键连接/断开 MetaMask，自动监听账户切换（`accountsChanged`）与网络切换（`chainChanged`）；提供“添加到 MetaMask”按钮，调用 `wallet_watchAsset` 将 MTC 导入钱包。 |
| FE-02 | 通证资产总览看板 | 卡片化展示当前钱包 MTC 余额、ETH 余额（用于支付 Gas）、合约总发行量、当前区块高度与合约地址（支持一键复制）。 |
| FE-03 | 任意地址余额查询 | 支持输入任意以太坊地址即时查询链上 MTC 余额，便于多账户联调演示。 |
| FE-04 | 代币转账工作台 | 支持填写收款地址（或从地址簿一键填入）、转账金额、链下备注；发送前校验余额与地址合法性，唤起 MetaMask 签名，实时反馈“签名中 → 等待出块确认 → 交易成功”状态，并自动同步至 Java 后端与 MySQL。 |
| FE-05 | 交易历史与区块详情 | 表格展示全量或当前账户的转账流水（交易哈希、发送方、接收方、金额、区块号、Gas 消耗、备注、时间），支持点击查看单笔交易的完整生命周期信息。 |
| FE-06 | 常用地址簿页面 | 管理常用测试账户别名（如“测试账号 A / 发行方账户”），与转账表单无缝联动。 |
| FE-07 | 课程原理与安全对照视图 | 内置可视化卡片说明 ERC-20 核心接口、一笔交易从签名到上链确认的 6 个阶段以及 The DAO 重入攻击防护要点，辅助课程答辩演示。 |

---

## 4. 系统架构设计

### 4.1 总体分层架构
```text
+-------------------------------------------------------------------+
|                     前端展示层 (Vue 3 + Vite + TS)                  |
|  [钱包连接/MetaMask]  [资产总览]  [转账表单]  [交易历史]  [地址簿]   |
+-------------------+-------------------------------+---------------+
                    | ethers.js (JSON-RPC / Signer) | HTTP / REST (Axios)
                    v                               v
+-----------------------------------+   +---------------------------+
|     以太坊本地测试链 (Ganache)     |   |  后端服务层 (Java 17)     |
|  - MetaCoin.sol (ERC-20 合约)     |<--|  - Spring Boot 3.2        |
|  - 状态树 / 区块 / Event 日志     |   |  - Web3j (只读链上同步)   |
+-----------------------------------+   |  - Spring Data JPA        |
                                        +-------------+-------------+
                                                      | JDBC
                                                      v
                                        +---------------------------+
                                        |   数据存储层 (MySQL 8.0)   |
                                        |  - token_transaction      |
                                        |  - address_book           |
                                        |  - wallet_account         |
                                        +---------------------------+
```

### 4.2 核心业务流程（转账交易生命周期）
1. **构造与校验**：用户在 Vue 3 前端填写收款地址、转账金额与备注，前端校验地址格式与余额充足性。
2. **钱包签名**：前端通过 `ethers.js` 调用合约 `transfer(to, amount)`，MetaMask 弹窗展示估算 Gas 费，用户使用私钥对交易进行 ECDSA 签名。
3. **广播入池**：签名后的交易广播至本地 Ganache 节点，进入交易池（Mempool）。
4. **EVM 执行与打包**：节点在 EVM 中执行 `MetaCoin.transfer`，扣除发送方余额、增加接收方余额、抛出 `Transfer` 事件并消耗 Gas，将交易打包进新区块。
5. **链下同步与落库**：前端监听到交易回执（Receipt，包含 `txHash`、`blockNumber`、`gasUsed`、`status`）后，自动调用 Java 后端接口将完整交易摘要与备注写入 MySQL，并刷新页面余额与交易列表。

---

## 5. 数据库设计（MySQL 8.0）

数据库名称：`metacoin_db`（字符集 `utf8mb4`）

### 5.1 `token_transaction`（链上交易记录表）
| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 ID |
| `tx_hash` | VARCHAR(66) | UNIQUE, NOT NULL | 交易哈希（`0x` 开头 66 位） |
| `from_address` | VARCHAR(42) | NOT NULL, INDEX | 发送方钱包地址（小写规范化） |
| `to_address` | VARCHAR(42) | NOT NULL, INDEX | 接收方钱包地址（小写规范化） |
| `amount` | DECIMAL(36, 18) | NOT NULL | 转账数量（MTC） |
| `gas_used` | BIGINT | DEFAULT 0 | 实际消耗 Gas |
| `gas_price_gwei` | DECIMAL(20, 9) | DEFAULT 0 | Gas 单价（Gwei） |
| `block_number` | BIGINT | DEFAULT 0 | 打包区块高度 |
| `status` | VARCHAR(20) | NOT NULL | 交易状态（`CONFIRMED` / `FAILED` / `PENDING`） |
| `tx_type` | VARCHAR(20) | NOT NULL | 类型（`TRANSFER` / `MINT` / `BURN`） |
| `remark` | VARCHAR(255) | NULL | 链下业务备注 |
| `created_at` | DATETIME | NOT NULL | 记录创建时间 |

### 5.2 `address_book`（常用地址簿表）
| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 ID |
| `owner_address` | VARCHAR(42) | NOT NULL, INDEX | 所属用户地址（`GLOBAL` 表示公共常用地址） |
| `label` | VARCHAR(64) | NOT NULL | 地址别名（如“测试账号 B”） |
| `wallet_address` | VARCHAR(42) | NOT NULL | 收款钱包地址 |
| `note` | VARCHAR(255) | NULL | 备注说明 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |

### 5.3 `wallet_account`（钱包账户缓存表）
| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 ID |
| `wallet_address` | VARCHAR(42) | UNIQUE, NOT NULL | 钱包地址 |
| `nickname` | VARCHAR(64) | NULL | 展示昵称 |
| `last_known_balance` | DECIMAL(36, 18) | DEFAULT 0 | 最近一次同步的 MTC 余额 |
| `updated_at` | DATETIME | NOT NULL | 最后更新时间 |

---

## 6. RESTful API 接口规划

| 方法 | 路径 | 功能说明 |
| :--- | :--- | :--- |
| `GET` | `/api/token/overview` | 获取通证基础信息、链上总发行量、当前区块高度、Gas Price 及链下统计指标 |
| `GET` | `/api/token/balance/{address}` | 查询指定地址的实时链上 MTC 余额并更新缓存 |
| `POST` | `/api/transactions` | 上报并持久化一笔已确认的链上交易及备注 |
| `GET` | `/api/transactions` | 查询交易流水（支持 `address`、`keyword`、`txType` 过滤） |
| `GET` | `/api/transactions/{txHash}` | 按交易哈希查询单笔交易详情 |
| `GET` | `/api/address-book` | 查询地址簿列表（支持按 `ownerAddress` 筛选） |
| `POST` | `/api/address-book` | 新增常用收款地址 |
| `DELETE` | `/api/address-book/{id}` | 删除指定地址簿记录 |

---

## 7. 非功能性需求与安全考量

1. **私钥零触碰原则**：用户转账签名完全在浏览器端 MetaMask 内部完成，Java 后端与 MySQL **绝不存储、不传输任何用户私钥或助记词**。
2. **合约安全防护**：
   - 采用 Solidity `0.8.20` 原生溢出保护，杜绝整型上溢/下溢攻击。
   - 严格校验 `from != address(0)` 与 `to != address(0)`，防止代币误打入黑洞地址。
   - 遵循 **Checks-Effects-Interactions（检查-生效-交互）** 模式，所有余额扣减先于外部回调与事件触发，从架构层面规避类似 **The DAO** 的重入攻击风险。
3. **容错与降级体验**：当本地 Ganache 尚未启动或未配置合约地址时，Java 后端仍可正常启动并提示节点离线状态；前端清晰指引用户配置本地网络与合约地址。

---

## 8. 课程报告内容映射表

| 课程报告要求 | 本系统对应实现与可引用素材 |
| :--- | :--- |
| (1) 技术解析：ERC-20 标准接口实现 | `contracts/contracts/MetaCoin.sol` 源码中 `balanceOf`、`transfer`、`approve`、`transferFrom` 及事件定义 |
| (2) 流程阐述：代币转账从发起到确认全过程 | 前端 `TransferPanel.vue` + MetaMask 签名 + Ganache 出块 + 后端 `token_transaction` 落库全链路 |
| (3) 核心分析：通证与货币的区别及价值支撑 | 前端「原理与安全」模块与 `mint`/`burn` 供给模型分析 |
| (4) 安全考量：The DAO 漏洞及本项目规避方案 | 合约中的 Checks-Effects-Interactions 范式、Solidity 0.8 溢出保护、权限修饰符 `onlyOwner` 及单元测试用例 |
