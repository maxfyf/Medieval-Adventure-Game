package application;

import java.util.ArrayList;

public class Shop    //商店类
{
	
	public static ArrayList<Item> items = new ArrayList<>();
	
	public Shop()
	{
		Item item;
		item = new Item("生命药剂", "使用后霍\n比特人血\n量+2", 2, "HPDrug.png");    //创建生命药剂道具
		items.add(item);
		item = new Item("暴击药剂", "购买后立\n刻使用，\n下次战斗\n若获得胜\n利，则对\n手血量-3", 2, "CSDrug.png");    //创建暴击药剂道具
		items.add(item);
		item = new Item("闪避符咒", "购买后立\n刻使用，\n下次战斗\n若失败，\n则霍比特\n人不用扣\n除血量", 3, "dodgeAmulet.png");    //创建闪避符咒道具
		items.add(item);
	}
	
	public static Item findItem(String name)    //根据道具名字寻找道具
	{
		for(Item item : items)
			if(item.name.equals(name))
				return item;
	    return null;
	}
	
	public static void sellItem(Item item)    //出售道具
	{
		items.remove(item);
	}
	
}
