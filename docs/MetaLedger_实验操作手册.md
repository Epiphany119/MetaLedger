# MetaLedger（元账本）实验操作手册

> **课程名称**：区块链技术（课程代码：21110062）  
> **对应选题**：项目一 — MetaCoin（以太坊基础通证）  
> **技术栈**：Solidity `0.8.20` (ERC-20) + Truffle + Ganache + MetaMask + Java 17 (Spring Boot 3 + Web3j) + Vue 3 + MySQL 8.0  

---

## 一、实验目的与环境准备

### 1.1 实验目的
1. 掌握以太坊本地私有测试链（Ganache）与智能合约框架（Truffle）的配置与部署流程。
2. 理解并实现符合 **ERC-20** 标准的 `MetaCoin (MTC)` 智能合约（`totalSupply`、`balanceOf`、`transfer`、`approve`、`transferFrom`）。
3. 掌握 **MetaMask** 浏览器钱包连接本地私有链、导入测试账户私钥、添加自定义通证及签署交易的全过程。
4. 体验“**链上资产确权 + 链下业务增强**”的全栈开发模式：通过 Java 17 Spring Boot + Web3j + MySQL 实现交易流水持久化、业务备注存储与链上状态监控。

### 1.2 实验环境清单
- **操作系统**：macOS（Apple Silicon）
- **后端与数据库**：JDK 17 / 21、Maven 3.8+、MySQL 8.0、IntelliJ IDEA
- **区块链与前端**：Node.js 18+、Ganache v7.9.2、Truffle v5.11.5、Vite 5 + Vue 3 + ethers.js v6
- **浏览器钱包**：Chrome + MetaMask 扩展程序

---

## 二、实验操作步骤详解

### 步骤 1：初始化 MySQL 数据库与启动本地以太坊测试链（Ganache）

1. 在 MySQL 8.0 中执行建库建表脚本 `sql/metacoin_init.sql`，创建数据库 `metacoin_db` 及三张核心业务表：`token_transaction`（链上交易记录）、`address_book`（常用地址簿）、`wallet_account`（账户余额缓存）。
2. 在 IntelliJ IDEA 终端 1 中运行一键启动脚本启动本地 Ganache 测试链（**保持该窗口持续运行**）：
   ```bash
   ./scripts/1_start_ganache.sh
   ```
   脚本采用 `--port 7545 --chain.chainId 1337 --wallet.deterministic` 参数，启动后自动生成 10 个各带 `1000 ETH` 的固定测试账户：
   - **账户 `(0)`（部署者 / 发行方）**：`0x90F8bf6A479f320ead074411a4B0e7944Ea8c9C1`
   - **账户 `(1)`（测试收款方）**：`0xFFcf8FDEE72ac11b5c542428B35EEF5769C409f0`

![启动 Ganache 本地以太坊测试链](../../../项目截图/01_启动Ganache本地以太坊测试链.png)

---

### 步骤 2：安装 Truffle 依赖并编译部署 MetaCoin 智能合约

1. 新开终端 2，执行合约编译与部署脚本：
   ```bash
   ./scripts/2_deploy_contract.sh
   ```
2. 首次运行会自动安装 Truffle 依赖包并下载 `solc 0.8.20` 编译器：

![安装 Truffle 合约编译依赖](../../../项目截图/02_安装Truffle合约编译依赖.png)

3. 编译完成后，Truffle 自动执行 `1_deploy_metacoin.js` 将 `MetaCoin.sol` 部署至 Ganache 本地链，实测部署结果如下：
   - **合约地址**：`0xe78A0F7E598Cc8b0Bb87894B0F60dD2a88d6a8Ab`
   - **部署区块号**：`#1`
   - **初始发行量**：`1,000,000 MTC`（全部分配给部署账户 `(0)`）
   - **消耗 Gas**：`791,794`（Gas Price `3.375 Gwei`，总成本 `0.00267230475 ETH`）

![MetaCoin 合约编译与部署成功](../../../项目截图/03_MetaCoin合约编译与部署成功.png)

---

### 步骤 3：启动 Java 17 Spring Boot 后端服务

1. 在 IntelliJ IDEA 中右键 `backend/pom.xml` 选择 **Add as Maven Project** 加载依赖。
2. 在本地 `backend/src/main/resources/application-local.yml` 中配置本机 MySQL 连接信息与上一步获取的合约地址（该文件已加入 `.gitignore`，避免敏感信息推送至 GitHub）；默认 `application.yml` 通过 `spring.profiles.active: local` 自动加载该配置。
3. 运行 `MetaCoinApplication`，Tomcat 在 `8080` 端口启动成功，同时确认右侧 `metacoin_db` 中三张业务表就绪：

![启动 Spring Boot 后端与 MySQL 数据库](../../../项目截图/04_启动SpringBoot后端与MySQL数据库.png)

---

### 步骤 4：启动 Vue 3 前端工作台

新开终端 3，执行前端一键启动脚本，自动安装依赖并启动 Vite 开发服务器（访问地址：`http://localhost:5173/`）：
```bash
./scripts/3_start_frontend.sh
```

![启动 Vue 3 前端开发服务器](../../../项目截图/05_启动Vue3前端开发服务器.png)

---

### 步骤 5：配置 MetaMask 本地网络与导入测试账户

1. 在浏览器安装 **MetaMask** 扩展并创建本地测试钱包。
2. 进入 **网络 → 添加自定义网络**，配置 `Ganache Local`：
   - **网络名称**：`Ganache Local`
   - **默认 RPC URL**：`http://127.0.0.1:7545`
   - **链 ID**：`1337`
   - **货币符号**：`ETH`

![MetaMask 添加 Ganache Local 网络](../../../项目截图/06_MetaMask添加GanacheLocal网络.png)

3. **开启测试网络显示**：在 MetaMask 网络筛选列表中打开 **显示测试网络（Show test networks）**，切换至 `Ganache Local`。
4. **导入测试账户 `(0)`**：点击左上角账户下拉框 → **添加账户或硬件钱包 → 私钥**，粘贴终端 1 中账户 `(0)` 对应的私钥完成导入，钱包立即显示剩余 `999.997 ETH`（已扣除部署合约所消耗的 Gas 费）。

---

### 步骤 6：连接钱包、发起 100 MTC 链上转账并签名确认

1. 浏览器打开 `http://localhost:5173/` 并刷新，在页面顶部粘贴合约地址 `0xe78A0F7E598Cc8b0Bb87894B0F60dD2a88d6a8Ab` 并点击 **应用地址**。
2. 点击右上角 **连接 MetaMask 钱包**（选中 `Imported Account 1`），并点击 **+ 添加 MTC 到 MetaMask** 将 `MTC` 通证导入小狐狸钱包。
3. 在「发起 MetaCoin 转账」表单中填入：
   - **收款方地址**：`0xFFcf8FDEE72ac11b5c542428B35EEF5769C409f0`（Ganache 账户 `(1)`）
   - **转账数量**：`100` MTC
   - **业务备注**：`test transfer`
4. 点击 **使用 MetaMask 签名并转账**，页面进入 `1/3 正在唤起 MetaMask 等待私钥签名...`，右侧 MetaMask 弹出签名确认框展示交互合约地址、金额与网络费，点击 **确认**：

![发起 100 MTC 转账并唤起 MetaMask 签名](../../../项目截图/07_发起100MTC转账并唤起MetaMask签名.png)

---

### 步骤 7：验证链上出块确认与余额实时变更

1. 交易经 Ganache 节点执行并打包至区块 `#2` 后，前端实时提示 **「3/3 转账成功，已写入链上账本并同步 MySQL！」** 并输出完整交易哈希：
   `0xfca79d6f065a28092859880fc024d58b5dc5afe30b93c78b5723165a4a37105d`

![链上转账确认并同步 MySQL 成功](../../../项目截图/08_链上转账确认并同步MySQL成功.png)

2. 在页面「链上余额即时查询」输入框中填入收款方地址 `0xFFcf8FDEE72ac11b5c542428B35EEF5769C409f0` 并查询，链上 `balanceOf` 返回 **`100.0 MTC`**；同时右侧 MetaMask 中发送方余额实时扣减为 **`999,900 MTC`**：

![链上余额查询 100 MTC 与钱包余额同步](../../../项目截图/09_链上余额查询100MTC与钱包余额同步.png)

3. 展开 MetaMask 资产列表中的「余额较低的代币 (1)」，可直接看到已导入的自定义 ERC-20 通证 **`MTC`（`999,900 MTC`）**，完成课程要求的 MetaMask 通证集成验收：

![MetaMask 钱包查看 MTC 自定义通证余额](../../../项目截图/10_MetaMask钱包查看MTC自定义通证余额.png)

---

### 步骤 8：验证 MySQL 链下数据库同步持久化

在 IntelliJ IDEA 的 Database 面板中打开 `metacoin_db.token_transaction` 表，确认该笔链上交易的核心凭据与链下备注均已准确落库：
- **交易哈希、发送方与接收方、金额**：

![MySQL 交易表落库验证 - 哈希与地址](../../../项目截图/11_MySQL交易表落库验证_哈希与地址.png)

- **Gas 消耗（`51450`）、Gas Price（`2 Gwei`）、区块高度（`2`）、状态（`CONFIRMED`）与链下备注（`test transfer`）**：

![MySQL 交易表落库验证 - 区块 Gas 与备注](../../../项目截图/12_MySQL交易表落库验证_区块Gas与备注.png)

- **Web 前端「交易历史 (1)」同步呈现**：切至前端「交易历史」标签页，页面直接从 Java 后端与 MySQL 拉取并渲染出完整交易哈希、发送/接收地址、数量 `100 MTC`、区块 `#2`、`51450 Gas`、绿色「已确认」状态与备注 `test transfer`：

![前端交易历史流水展示页](../../../项目截图/15_前端交易历史流水展示页.png)

---

### 步骤 9：前端扩展功能与课程原理对照视图展示

1. **常用地址簿管理（MySQL 持久化）**：页面自动加载 MySQL `address_book` 中保存的 2 条常用测试账户，支持一键点击「向TA转账」填入收款地址，也可自由新增或删除：

![前端常用地址簿已加载数据页](../../../项目截图/16_前端常用地址簿已加载数据页.png)

2. **通证原理与安全对照视图**：系统内置课程报告 4 大核心模块的对比说明卡片（ERC-20 接口、转账生命周期、通证与货币区别、The DAO 安全防护），便于课堂答辩演示：

![前端通证原理与安全对照视图](../../../项目截图/14_前端通证原理与安全对照视图.png)

---

### 步骤 10：新增地址簿联系人与 12,345 MTC 完整业务联动实测

1. **新增常用联系人并验证 MySQL 持久化**：在「常用地址簿」中新增联系人「好兄弟」（Ganache 账户 `(2)`：`0x22d491Bde2303f2f43325b2108D26f1eAbA1e32b`），前端列表实时更新为 3 条，同时 MySQL `address_book` 表准确写入第 3 行记录：

![常用地址簿新增联系人好兄弟](../../../项目截图/17_常用地址簿新增联系人好兄弟.png)

![MySQL 地址簿表新增记录验证](../../../项目截图/18_MySQL地址簿表新增记录验证.png)

2. **从地址簿快捷选人发起 12,345 MTC 转账**：回到「转账与余额查询」，通过下拉框一键选取「好兄弟」，填写 `12345` MTC 与备注「好兄弟」，唤起 MetaMask 确认（清晰显示金额 `12,345 MTC`、交互合约与网络费 `0.0001 ETH`）：

![快捷选择地址簿发起 12345 MTC 转账签名](../../../项目截图/19_快捷选择地址簿发起12345MTC转账签名.png)

3. **交易确认与钱包余额实时扣减**：打包至区块 `#3` 后输出交易哈希 `0x52f2f298e74c9019fac92ac590dbeb765a493e93252457f56e7c00a64f159b80`，发送方 MetaMask 余额同步更新为 `987,555 MTC`：

![12345 MTC 转账确认并更新 MetaMask 余额](../../../项目截图/20_12345MTC转账确认并更新MetaMask余额.png)

4. **链上余额查询、前端交易历史与 MySQL 双笔记录核验**：
   - 链上调用 `balanceOf` 查得「好兄弟」账户到账 **`12345.0 MTC`**：

![链上余额查询好兄弟账户 12345 MTC](../../../项目截图/21_链上余额查询好兄弟账户12345MTC.png)

   - 前端「交易历史 (2)」完整渲染两笔链上流水（区块 `#3` 的 `12,345 MTC` 与区块 `#2` 的 `100 MTC`）：

![前端交易历史 2 笔流水特写](../../../项目截图/22_前端交易历史2笔流水特写.png)

   - MySQL `token_transaction` 表同步保存全部 2 笔交易的哈希、地址、金额、Gas 消耗（`51450` / `51462`）、区块号与业务备注：

![MySQL 交易表 2 笔记录 - 哈希与金额](../../../项目截图/23_MySQL交易表2笔记录_哈希与金额.png)

![MySQL 交易表 2 笔记录 - 区块 Gas 与备注](../../../项目截图/24_MySQL交易表2笔记录_区块Gas与备注.png)

---

## 三、实验验收总结

本手册全部 24 张实测截图已完整覆盖 **Ganache 启链 → Truffle 编译部署 → Spring Boot & MySQL 启动 → Vue 3 启动 → MetaMask 配网与导入 → 常用地址簿 CRUD → 多笔链上转账签名 → 余额实时查询 → 前端交易流水与 MySQL 持久化核验 → 通证原理安全对照** 完整闭环。
