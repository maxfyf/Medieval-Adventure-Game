package application;

import java.util.Random;

public class Hobbit extends Creature implements Buyable    //霍比特人
{
	
	private final int HPmax = 9;    //可能的血量上限
	private final int HPmin = 5;    //可能的血量下限
	
	public boolean criticalStrike = false;    //记录暴击状态
	public boolean dodgeAmuletProtected = false;    //记录闪避状态
	
	@Override
	public void setName()
	{
		this.name = "霍比特人";
	}
	
	@Override
	public void setHP()
	{
		Random random = new Random();
    	this.HealthPoint = random.nextInt(HPmax - HPmin + 1) + HPmin;
	}
	
	@Override
	public void setImagePath()
	{
		this.imagePath = "Hobbit.png";
	}
	
	@Override
	public void buy(Item item)    //购买道具
	{
		this.coin.pay(item.price);
		Backpack.items.add(item);
	}
	
}
