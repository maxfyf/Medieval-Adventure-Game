package application;

import java.util.Random;

public class Elf extends Creature implements Fightable    //精灵
{

	@Override
	public void setName()
	{
		this.name = "精灵";
	}
    
	@Override
	public void setHP()
	{
		this.HealthPoint = 7;
	}

	@Override
	public void setImagePath()
	{
		this.imagePath = "Elf.png";
	}
	
	@Override
	public boolean fight(Hobbit hobbit, int level)
	{
		if(Main.coinType.get(Main.levelnum - 1) == CoinType.One)
			this.fightResult = "本关卡金币为真币\n";
		else
			this.fightResult = "本关卡金币为假金币\n";
		boolean fought;
		if(hobbit.HealthPoint < 2)    //霍比特人不敢打
		{
			this.fightResult += "霍比特人血量不足，未发生战斗，金币归精灵";
	    	obtainCoin(Main.coinType.get(Main.levelnum - 1));
	    	fought = false;
		}
	    else    //打架
	    {
	    	Random random = new Random();
	    	double r = random.nextDouble();
	    	if(r < 0.8)
	    	{
	    		this.fightResult += "精灵获得胜利，金币归精灵";
	    		if(!hobbit.dodgeAmuletProtected)    //未闪避
    	    		hobbit.updateHP(-2);
	    		obtainCoin(Main.coinType.get(Main.levelnum - 1));
	    	}
	    	else
	    	{
	    		this.fightResult += "霍比特人胜利，金币归霍比特人";
	    		if(hobbit.criticalStrike)    //暴击
	    			updateHP(-3);
	    		else
	    			updateHP(-2);
	    		hobbit.obtainCoin(Main.coinType.get(Main.levelnum - 1));
	    	}
	    	fought = true;
	    }
    	return fought;
	}
	
}
