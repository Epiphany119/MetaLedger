const MetaCoin = artifacts.require("MetaCoin");

contract("MetaCoin", (accounts) => {
  const [owner, alice, bob] = accounts;
  const DECIMALS = web3.utils.toBN("1000000000000000000"); // 10^18

  it("应正确初始化代币元数据并将初始发行量分配给部署者", async () => {
    const instance = await MetaCoin.deployed();
    const name = await instance.name();
    const symbol = await instance.symbol();
    const totalSupply = await instance.totalSupply();
    const ownerBalance = await instance.balanceOf(owner);

    assert.equal(name, "MetaCoin", "代币名称应为 MetaCoin");
    assert.equal(symbol, "MTC", "代币符号应为 MTC");
    assert.equal(
      totalSupply.toString(),
      web3.utils.toBN(1000000).mul(DECIMALS).toString(),
      "总发行量应为 1,000,000 MTC"
    );
    assert.equal(ownerBalance.toString(), totalSupply.toString(), "部署者应持有全部初始代币");
  });

  it("应支持账户间正常转账并触发 Transfer 事件", async () => {
    const instance = await MetaCoin.deployed();
    const amount = web3.utils.toBN(500).mul(DECIMALS);

    const tx = await instance.transfer(alice, amount, { from: owner });
    const aliceBalance = await instance.balanceOf(alice);

    assert.equal(aliceBalance.toString(), amount.toString(), "Alice 余额应为 500 MTC");
    assert.equal(tx.logs[0].event, "Transfer", "应触发 Transfer 事件");
    assert.equal(tx.logs[0].args.from, owner);
    assert.equal(tx.logs[0].args.to, alice);
  });

  it("余额不足时应拒绝转账", async () => {
    const instance = await MetaCoin.deployed();
    const hugeAmount = web3.utils.toBN(999999).mul(DECIMALS);
    try {
      await instance.transfer(bob, hugeAmount, { from: alice });
      assert.fail("预期应抛出余额不足异常");
    } catch (err) {
      assert.include(err.message, "exceeds balance", "错误信息应包含余额不足提示");
    }
  });

  it("应支持 approve 与 transferFrom 授权划转", async () => {
    const instance = await MetaCoin.deployed();
    const approveAmount = web3.utils.toBN(100).mul(DECIMALS);

    await instance.approve(bob, approveAmount, { from: alice });
    const allowance = await instance.allowance(alice, bob);
    assert.equal(allowance.toString(), approveAmount.toString());

    await instance.transferFrom(alice, bob, approveAmount, { from: bob });
    const bobBalance = await instance.balanceOf(bob);
    assert.equal(bobBalance.toString(), approveAmount.toString(), "Bob 应收到 100 MTC");
  });

  it("非合约所有者调用 mint 应被拒绝", async () => {
    const instance = await MetaCoin.deployed();
    const mintAmount = web3.utils.toBN(10).mul(DECIMALS);
    try {
      await instance.mint(alice, mintAmount, { from: alice });
      assert.fail("非所有者不应允许增发");
    } catch (err) {
      assert.include(err.message, "caller is not the owner");
    }
  });
});
