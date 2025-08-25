package application;

import java.util.ArrayList;

public class Backpack
{
    public static ArrayList<Item> items = new ArrayList<>();    //存储道具信息
    
    public static void remove(String name)    //移除道具
    {
    	for(int i = 0; i < items.size(); i++)
    	{
    	    if(items.get(i).name.equals(name))
    	    	items.remove(i);
    	}
    }
}
