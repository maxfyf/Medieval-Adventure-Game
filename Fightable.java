package application;

public interface Fightable    //打架的行为，以接口表示。由于方法由一个对象实现，且三种对手行为不同，故将接口给对手使用
{
	
	boolean fight(Hobbit hobbit, int level);

}
