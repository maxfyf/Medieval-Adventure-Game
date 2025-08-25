package application;

public class Item    //商店中商品类
{
	
	public String name;
	public String function;
	public int price;
	public String imagePath;
	
	public Item(String name, String function, int price, String imagePath)
	{
		this.name = name;
		this.function = function;
		this.price = price;
		this.imagePath = imagePath;
	}
	
}
