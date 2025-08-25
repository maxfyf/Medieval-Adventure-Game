package application;

public class NormalLevel extends Level    //普通关卡
{
	
	public static boolean fought;
    
	public void fight(Hobbit hobbit, Creature creature, int levelNum)
	{
		if(creature instanceof Dwarf)
			fought = ((Dwarf)creature).fight(hobbit, levelNum);
		else if(creature instanceof Elf)
			fought = ((Elf)creature).fight(hobbit, levelNum);
		else if(creature instanceof Orc)
			fought = ((Orc)creature).fight(hobbit, levelNum);
		else
			fought = false;
		if(hobbit.criticalStrike)
		{
			hobbit.criticalStrike = false;
			Backpack.remove("暴击药剂");
		}
		if(hobbit.dodgeAmuletProtected)
		{
			hobbit.dodgeAmuletProtected = false;
			Backpack.remove("闪避符咒");
		}
		if(fought)
		{
			if(hobbit.HealthPoint <= 0)    //检查霍比特人是否死亡，死亡则生命值设为零
			{
				hobbit.alive = false;
				hobbit.HealthPoint = 0;
			    Level.end = true;
			}
			if(creature.HealthPoint <= 0)    //检查对手是否死亡，死亡则生命值设为零
			{
				creature.alive = false;
				creature.HealthPoint = 0;
			    Level.end = true;
			}
		}
	}
	
	@Override
	public void endLevel(Hobbit hobbit, Creature creature)    //结束关卡更新
	{
		if(hobbit.alive)
		{
		    if(hobbit.HealthPoint <= 2)    //检查霍比特人是否进入受伤状态
		    {
			    hobbit.updateHP(-1);    //受伤时扣一滴血
			    if(hobbit.HealthPoint == 0)    //检查霍比特人是否重伤死亡
			    	hobbit.alive = false;
		    }
		    else    //未受伤时加一滴血
			    hobbit.updateHP(1);
		}
		if(creature.alive)    //对手加一滴血
    		creature.updateHP(1);
	}
	
}
