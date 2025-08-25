package application;

enum CoinType    //不同面额的真假金币以枚举类型罗列
{
	One,    //一元真金币
	Two,    //二元真金币
	FakeOne,    //一元假金币
	FakeTwo;    //二元假金币
}


public class Coin    //金币类，对象类似于某个物种的钱包
{
	
	public int[] wallet;    //存储不同面额的真假金币数目
	
	public Coin()
	{
		wallet = new int[4];    //与枚举类型中四个成员相对应
		wallet[0] = 0;
		wallet[1] = 0;
		wallet[2] = 0;
		wallet[3] = 0;
	}
	
	public void addCoin(CoinType coinType)    //获得金币
	{
		switch(coinType)
		{
		    case One:
		    	++wallet[0];
		    	break;
		    case Two:
		    	++wallet[1];
		    	break;
		    case FakeOne:
		    	++wallet[2];
		    	break;
		    default:
		    	++wallet[3];
		    	break;
		}
	}
	
	public int getValue()    //计算某个钱包中所有金币的实际价值总和
	{
		return wallet[0] + 2 * wallet[1];
	}
	
	public void pay(int value)    //付款，优先支出大面额，以递归实现
	{
		if(value > 1)
		{
			if(wallet[1] > 0)
			{
				--wallet[1];
				pay(value - 2);
			}
			else
			{
				--wallet[0];
				pay(value - 1);
			}
		}
		else if(value == 1)
		{
			if(wallet[0] > 0)
			{
				--wallet[0];
				return;
			}
			else
			{
				--wallet[1];    //找零
				++wallet[0];
				return;
			}
		}
		else
		    return;
	}

}
