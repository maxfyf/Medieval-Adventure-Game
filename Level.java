package application;

public abstract class Level    //关卡抽象类，处理一个关卡的信息
{
	
	public static boolean end = false;
	
	public abstract void endLevel(Hobbit hobbit, Creature creature);    //结束关卡更新信息抽象类
	
}
