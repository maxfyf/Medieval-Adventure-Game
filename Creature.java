package application;

public abstract class Creature    //物种抽象类
{
	
	public String name;    //名字
    public int HealthPoint;    //生命值
    public Coin coin;    //钱包
    public boolean alive = true;    //生存状态
    public String imagePath;    //图标路径
    public String fightResult = null;    //战斗结果
    
	public Creature()
	{
		setName();
		setHP();
		this.coin = new Coin();
		setImagePath();
	}
	
	protected abstract void setName();    //设置名字
	
	protected abstract void setHP();    //设置初始血量
	
	protected abstract void setImagePath();    //设置图标路径
	
	protected void updateHP(int n)    //更新血量
	{
		this.HealthPoint += n;
	}
	
	protected void obtainCoin(CoinType coinType)    //获得金币
	{
		coin.addCoin(coinType);
	}
	
	protected void payCoin(int n)    //支付金币
	{
		coin.pay(n);
	}
	
}
