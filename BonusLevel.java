package application;

public class BonusLevel extends Level    //奖励关卡
{
    
	@Override
	public void endLevel(Hobbit hobbit, Creature creature)    //结束关卡更新
	{
		if(hobbit.alive && creature.alive)
		{
		    hobbit.coin.addCoin(CoinType.Two);    //双方都存活时各获得一枚面额为二的真金币
		    creature.coin.addCoin(CoinType.Two);
		}
		if(hobbit.alive)    //双方都存活时各血量加二
		    hobbit.updateHP(2);
		if(creature.alive)
    		creature.updateHP(2);
	}
	
}
