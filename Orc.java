package application;

import java.util.Random;

public class Orc extends Creature implements Fightable    //兽人
{

	@Override
	public void setName()
	{
		this.name = "兽人";
	}
    
	@Override
	public void setHP()
	{
		this.HealthPoint = 8;
	}

	@Override
	public void setImagePath()
	{
		this.imagePath = "Orc.png";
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
			this.fightResult += "霍比特人血量不足，未发生战斗，金币归兽人";
	    	obtainCoin(Main.coinType.get(Main.levelnum - 1));
	    	fought = false;
		}
	    else    //打架
	    {
	    	Random random = new Random();
	    	double r = random.nextDouble();
	    	double possibility;
	    	if(this.HealthPoint < hobbit.HealthPoint)
	    		possibility = 0.3;
	    	else if(this.HealthPoint == hobbit.HealthPoint)
	    		possibility = 0.4;
	    	else
	    		possibility = 0.6;
	    	if(r < possibility)
	    	{
	    		this.fightResult += "兽人获得胜利，金币归兽人";
	    		if(!hobbit.dodgeAmuletProtected)    //未闪避
    	    		hobbit.updateHP(-2);
	    		obtainCoin(Main.coinType.get(Main.levelnum - 1));
	    	}
	    	else
	    	{
	    		this.fightResult += "霍比特人获得胜利，金币归霍比特人";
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
