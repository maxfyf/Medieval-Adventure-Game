package application;
	
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import java.util.Random;
import java.util.ArrayList;

enum LevelType    //不同类型关卡罗列
{
	NormalLevel,
	BonusLevel;
}

public class Main extends Application
{

	/*测试前修改为解压后文件夹路径，结尾处加上斜杠，否则图片无法显示*/
	private static String prefix = "file:\\C:\\Users\\MaxF\\OneDrive\\Files\\Java\\lab\\lab9\\src\\application\\";    //图片文件路径前缀
	
    public static int stageWidth = 800;    //窗口宽度
    public static int stageHeight = 450;    //窗口高度
    public static int arcRadius = 10;    //圆角矩形圆角曲率半径
    public static int duration = 3;    //提示非法输入文本持续时长
	public static String destination = null;    //目的地
	public static int levelNum = 0;    //关卡数
	public static ArrayList<LevelType> levelType = new ArrayList<>();    //每一个关卡类型
	public static ArrayList<CoinType> coinType = new ArrayList<>();    //每一个关卡的金币类型
	public static int totalValue;    //总金币价值
	public static Level level;
	public static Hobbit hobbit = new Hobbit();
	public static Creature creature;    //对手
	private static boolean end = false;    //标记是否游戏结束
	private static Button next = new Button();    //标记切换关卡按钮
	public static int levelnum = 0;    //记录当前关卡号
	private static int i;    //循环计数器
	private static int HPmark;    //生命药剂标记
	private static int CSmark;    //暴击药剂标记
	private static int DAPmark;    //闪避符咒标记
	private static Label hurt = null;    //初始界面重伤标签
	private static Label hurtLabel = null;    //状态界面重伤标签
	
	public static void main(String[] args)
	{
		launch(args);
	}
	
	public Rectangle drawRectangle(Pane root, int width, int height, int x, int y, boolean haveArc, int size, String str)    //绘制带居中文本的矩形边框
	{
		Rectangle rect = new Rectangle(width, height);
		if(haveArc)
		{
			rect.setArcWidth(arcRadius);
			rect.setArcHeight(arcRadius);
		}
		rect.setLayoutX(x);
		rect.setLayoutY(y);
		rect.setStroke(Color.BLACK);
		rect.setFill(null);
		Text text = new Text(str);
        text.setFont(Font.font("Arial", size));
		double textWidth = text.getLayoutBounds().getWidth();
        double textHeight = text.getLayoutBounds().getHeight();
        text.setLayoutX(x + width / 2 - textWidth / 2);
        text.setLayoutY(y + height / 2 + textHeight / 4);
        root.getChildren().add(rect);
        root.getChildren().add(text);
        return rect;
	}
	
	public Button drawButton(Pane root, int width, int height, int x, int y, int size, String str)    //绘制带文本的按钮
	{
		Button button = new Button(str);
		button.setPrefSize(width, height);
		button.setLayoutX(x);
		button.setLayoutY(y);
        button.setFont(Font.font("Arial", size));
		root.getChildren().add(button);
		return button;
	}
	
	public TextField drawInputField(Pane root, int width, int height, int x, int y, int size, String str)    //绘制带提示文本的输入窗格
	{
		TextField textField = new TextField();
		textField.setPrefSize(width, height);
		textField.setLayoutX(x);
		textField.setLayoutY(y);
        textField.setFont(Font.font("Arial", size));
		textField.setPromptText(str);
		root.getChildren().add(textField);
		return textField;
	}
	
	public Label drawLabel(Pane root, int width, int height, int x, int y, int size, String str)    //绘制文本
	{
		Label label = new Label(str);
		label.setPrefSize(width, height);
		label.setLayoutX(x);
		label.setLayoutY(y);
        label.setFont(Font.font("Arial", size));
		root.getChildren().add(label);
		return label;
	}
	
	public Label showHintLabel(Pane root, int width, int height, int x, int y, int size, String str)    //绘制出现3秒后消失的文本，提示非法输入
	{
		Label label = new Label(str);
		label.setPrefSize(width, height);
		label.setLayoutX(x);
		label.setLayoutY(y);
        label.setFont(Font.font("Arial", size));
		root.getChildren().add(label);
		Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(duration), a -> label.setVisible(false)));
		timeline.setOnFinished(e -> label.setText(str));
		timeline.play();
		return label;
	}
	
	public ImageView drawImage(Pane root, int width, int height, int x, int y, boolean preserveRatio, String imagePath)    //绘制png类型图片
	{
		ImageView imageView;
		try
		{
			Image image = new Image(prefix + imagePath);
			imageView = new ImageView(image);
			imageView.setFitWidth(width);
			imageView.setFitHeight(height);
	    	imageView.setLayoutX(x);
	    	imageView.setLayoutY(y);
			if(preserveRatio)
	    		imageView.setPreserveRatio(true);
			Platform.runLater(() ->
	    	{
	    		root.getChildren().add(imageView);
	    	});
			return imageView;
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return null;
	}	

	private static void initGame()    //初始化游戏
	{
		Random random = new Random();
		double r1 = 3 * random.nextDouble();    //确定对手种类
		if(r1 < 1)
			creature = new Dwarf();
		else if(r1 >= 1 && r1 < 2)
			creature = new Elf();
		else
			creature = new Orc();
		int r2;
		int bonusNum = 0;    //确定奖励关卡分布
		boolean[] isBonusLevel = new boolean[levelNum];
		for(i = 0; i < levelNum; i++)
			isBonusLevel[i] = false;
		while(bonusNum < levelNum / 3)
		{
			r2 = random.nextInt(levelNum);
			if(!isBonusLevel[r2])
			{
				isBonusLevel[r2] = true;
				++bonusNum;
			}
		}
		for(i = 0; i < levelNum; i++)
		{
			if(isBonusLevel[i])
				levelType.add(LevelType.BonusLevel);
			else
				levelType.add(LevelType.NormalLevel);
		}
		totalValue = 0;
		for(int level = 0; level < levelNum; level++)    //确定普通关卡金币真伪，并计算总金币价值
		{
		    if(!isBonusLevel[level])
		    {
		    	r1 = random.nextDouble();
		    	if(r1 < 0.7)
		    	{
		    	    coinType.add(CoinType.One);
		    	    ++totalValue;
		    	}
		    	else
		    		coinType.add(CoinType.FakeOne);
		    }
		    else
		    {
		    	coinType.add(CoinType.Two);
		    	totalValue += 4;
		    }
		}
		new Shop();    //初始化商店
	}
	
	@Override
	public void start(Stage primaryStage)    //欢迎界面
	{
		try
		{
			primaryStage.setTitle("中世纪魔法世界闯关小游戏");
			Pane root = new Pane();
			Scene welcomeScene = new Scene(root, stageWidth, stageHeight);
			drawRectangle(root, 600, 150, stageWidth / 2 - 300, 50, false, 30, "欢迎来到中世纪魔法世界闯关小游戏！");    //欢迎信息
			TextField dstField = drawInputField(root, 400, 50, stageWidth / 2 - 200, 230, 16, "请输入目的地名称（长度为4至16个字符）");    //输入目的地窗格
			TextField levelNumField = drawInputField(root, 400, 50, stageWidth / 2 - 200, 310, 16, "请输入关卡数");    //输入关卡数窗格
			next = drawButton(root, 100, 50, stageWidth / 2 - 75 - 100, 380, 16, "开始游戏");    //开始游戏按钮
			Button endGame = drawButton(root, 100, 50, stageWidth / 2 + 75, 380, 16, "退出游戏");    //退出游戏按钮
			primaryStage.setScene(welcomeScene);
			primaryStage.show();
			next.setOnAction(event ->    //按下开始游戏按钮
			{
				destination = dstField.getText();
				int len = destination.length();
				if(len == 0)    //未输入目的地
				{
					dstField.clear();
					showHintLabel(root, 120, 50, stageWidth / 2 + 210, 230, 12, "X请输入目的地名称");
					destination = null;
				}
				else if(len < 4)    //输入目的地长度小于4
				{
					dstField.clear();
					showHintLabel(root, 120, 50, stageWidth / 2 + 210, 230, 12, "X目的地名称长度不得\n   小于4");
					destination = null;
				}
				else if(len > 16)    //输入目的地长度大于16
				{
					dstField.clear();
					showHintLabel(root, 120, 50, stageWidth / 2 + 210, 230, 12, "X目的地名称长度不得\n   大于16");
					destination = null;
				}
				else if(destination.charAt(0) == ' ')    //输入目的地以空格开头
				{
					dstField.clear();
					showHintLabel(root, 120, 50, stageWidth / 2 + 210, 230, 12, "X目的地名称不得以空\n   格开头");
					destination = null;
				}
				else if(destination.charAt(len - 1) == ' ')    //输入目的地以空格结尾
				{
					dstField.clear();
					showHintLabel(root, 120, 50, stageWidth / 2 + 210, 230, 12, "X目的地名称不得以空\n   格结尾");
					destination = null;
				}
				else;
				String levelNumStr = levelNumField.getText();
				try
				{
					levelNum = Integer.parseInt(levelNumStr);    //判断输入关卡数是否为整数
					if(levelNum <= 0)    //判断输入关卡数是否为正
					{
						levelNumField.clear();
						showHintLabel(root, 120, 50, stageWidth / 2 + 210, 310, 12, "X关卡数必须为正整数");
						levelNum = 0;
					}
				}
				catch(NumberFormatException e)
				{
					levelNumField.clear();
					showHintLabel(root, 120, 50, stageWidth / 2 + 210, 310, 12, "X关卡数格式不符");
				}
				if(destination != null && levelNum != 0)
				{
					initGame();
					++levelnum;
					enterLevel(primaryStage);    //两个输入均符合要求，进入第一关
				}
				else
				{
					destination = null;
					levelNum = 0;
				}
			});
			endGame.setOnAction(event ->    //退出游戏
			{
				System.exit(0);
				primaryStage.close();
			});
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	
	private void openShop(Pane root, Button openShop, ArrayList<ImageView> HobbitCoin)    //打开商店窗口
	{
		Stage shopStage = new Stage();
		Pane pane = new Pane();
		Scene scene = new Scene(pane, 450, 460);
		shopStage.setTitle("商店系统");
		drawLabel(pane, 200, 100, 165, -10, 32, "商店系统");
		shopStage.show();
		shopStage.setScene(scene);
		if(Shop.items.size() == 0)    //商品售罄
		{
			drawLabel(pane, 150, 75, 155, 200, 28, "商品已售罄!");
			root.getChildren().remove(openShop);
		}
		else
		{
			GridPane grid = new GridPane();    //grid作为表格容器与界面pane的子结点
			Text text;
			Button button;
			Image image = null;
			ImageView imageView = null;
			ArrayList<Button> buttonList = new ArrayList<>();
			text = new Text("道具名称");    //第一列
			text.setFont(Font.font("Arial", 16));
	        GridPane.setMargin(text, new Insets(10, 10, 10, 10));
			grid.add(text, 0, 0);
			text = new Text("道具图案");
			text.setFont(Font.font("Arial", 16));
	        GridPane.setMargin(text, new Insets(10, 10, 10, 10));
			grid.add(text, 0, 1);
			text = new Text("道具作用");
			text.setFont(Font.font("Arial", 16));
	        GridPane.setMargin(text, new Insets(10, 10, 10, 10));
			grid.add(text, 0, 2);
			text = new Text("道具价格");
			text.setFont(Font.font("Arial", 16));
	        GridPane.setMargin(text, new Insets(10, 10, 10, 10));
			grid.add(text, 0, 3);
			text = new Text("购买道具\n的按钮");
			text.setFont(Font.font("Arial", 16));
	        GridPane.setMargin(text, new Insets(10, 10, 10, 10));
			grid.add(text, 0, 4);
			int column = 0;
			for(Item item : Shop.items)    //每一个商品建立一列
			{
				++column;
				text = new Text(item.name);    //商品名字
				text.setFont(Font.font("Arial", 16));
		        GridPane.setMargin(text, new Insets(10, 10, 10, 10));
				grid.add(text, column, 0);
				try    //商品图像
				{
					image = new Image(prefix + item.imagePath);
					imageView = new ImageView(image);
					imageView.setFitWidth(65);
					imageView.setFitHeight(65);
					GridPane.setMargin(imageView, new Insets(10, 0, 10, 10));
			    	imageView.setPreserveRatio(true);
				}
				catch(Exception e)
				{
					e.printStackTrace();
				}
				grid.add(imageView, column, 1);
				text = new Text(item.function);    //商品作用
				text.setFont(Font.font("Arial", 16));
		        GridPane.setMargin(text, new Insets(10, 10, 10, 10));
				grid.add(text, column, 2);
				text = new Text("￥" + String.valueOf(item.price));    //商品价格
				text.setFont(Font.font("Arial", 16));
		        GridPane.setMargin(text, new Insets(10, 30, 10, 30));
				grid.add(text, column, 3);
				if(hobbit.coin.getValue() < item.price)    //购买商品按钮
				    button = new Button("买不起");
				else
					button = new Button("买买买");
		        button.setFont(Font.font("Arial", 16));
				button.setPrefSize(85, 60);
				buttonList.add(button);
				grid.add(button, column, 4);
			}
			grid.setGridLinesVisible(true);
			pane.getChildren().add(grid);
			grid.setLayoutX((450 - 85 * (1 + buttonList.size())) / 2);
			grid.setLayoutY(70);
			for(Button btn : buttonList)
			{
				btn.setOnAction(event ->
				{
					int col = GridPane.getColumnIndex(btn);
					Text nameText = (Text)grid.getChildren().get(5 * col);
				    String name = nameText.getText();
					Item item = Shop.findItem(name);
					if(item.price <= hobbit.coin.getValue())    //判断买得起
					{
						hobbit.buy(item);
						Shop.sellItem(item);
						for(Button b : buttonList)    //清除购买按钮
							grid.getChildren().remove(b);
						buttonList.clear();
						Text success = new Text("购买成功");    //所购商品按钮位置处提示购买成功
						success.setFont(Font.font("Arial", 16));
				        GridPane.setMargin(success, new Insets(10, 10, 10, 10));
						grid.add(success, col, 4);
						root.getChildren().remove(openShop);    //移除主窗口上查看商店按钮
						int HobbitCoinEnd = 25;    //重新绘制主窗口上霍比特人状态栏的金币
						for(ImageView iView : HobbitCoin)
							root.getChildren().remove(iView);
						HobbitCoin.clear();
						int len = hobbit.coin.wallet[1] * 30 + (hobbit.coin.wallet[0] + hobbit.coin.wallet[2]) * 20;
						if(len < 210)
						{
							for(i = 0; i < hobbit.coin.wallet[1]; i++)
			    			{
			    				HobbitCoin.add(drawImage(root, 30, 30, HobbitCoinEnd, 130, true, "coin.png"));
			    			    HobbitCoinEnd += 30;
			    			}
			    			for(i = 0; i < hobbit.coin.wallet[0]; i++)
			    			{
			    				HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "coin.png"));
			    			    HobbitCoinEnd += 20;
			    			}
			    			for(i = 0; i < hobbit.coin.wallet[2]; i++)
			    			{
			    				HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "fakecoin.png"));
			    			    HobbitCoinEnd += 20;
			    			}
						}
						else    //画不下，以省略号代替
						{
							int[] omitCoin = new int[3];
							omitCoin[0] = omitCoin[1] = omitCoin[2] = 0;
							int dif = len - 210;
							if(hobbit.coin.wallet[2] > 3)
							{
								len = 20 * (hobbit.coin.wallet[2] - 3);
								if(len > dif)
								{
									if(dif % 20 == 0)
										omitCoin[2] = dif / 20 + 2;
									else
										omitCoin[2] = dif / 20 + 3;
									dif = 0;
								}
								else
								{
									omitCoin[2] = hobbit.coin.wallet[2] - 1;
								    dif -= len;
								}
							}
							if(dif != 0 && hobbit.coin.wallet[0] > 3)
							{
								len = 20 * (hobbit.coin.wallet[0] - 3);
								if(len > dif)
								{
									if(dif % 20 == 0)
										omitCoin[0] = dif / 20 + 2;
									else
										omitCoin[0] = dif / 20 + 3;
									dif = 0;
								}
								else
								{
									omitCoin[0] = hobbit.coin.wallet[0] - 1;
								    dif -= len;
								}
							}
							if(dif != 0)
							{
								if(dif % 30 == 0)
									omitCoin[1] = dif / 30 + 2;
								else
									omitCoin[1] = dif / 30 + 3;
								dif = 0;
							}
							for(i = 0; i < hobbit.coin.wallet[1] - omitCoin[1]; i++)
			    			{
			    				HobbitCoin.add(drawImage(root, 30, 30, HobbitCoinEnd, 130, true, "coin.png"));
			    			    HobbitCoinEnd += 30;
			    			}
							if(omitCoin[1] != 0)
							{
								HobbitCoin.add(drawImage(root, 30, 30, HobbitCoinEnd, 130, true, "omission.png"));
								HobbitCoinEnd += 30;
								HobbitCoin.add(drawImage(root, 30, 30, HobbitCoinEnd, 130, true, "coin.png"));
			    			    HobbitCoinEnd += 30;
							}
			    			for(i = 0; i < hobbit.coin.wallet[0] - omitCoin[0]; i++)
			    			{
			    				HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "coin.png"));
			    			    HobbitCoinEnd += 20;
			    			}
			    			if(omitCoin[0] != 0)
							{
								HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "omission.png"));
								HobbitCoinEnd += 20;
								HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "coin.png"));
			    			    HobbitCoinEnd += 20;
							}
			    			for(i = 0; i < hobbit.coin.wallet[2] - omitCoin[2]; i++)
			    			{
			    				HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "fakecoin.png"));
			    			    HobbitCoinEnd += 20;
			    			}
			    			if(omitCoin[2] != 0)
							{
								HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "omission.png"));
								HobbitCoinEnd += 20;
								HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "fakecoin.png"));
			    			    HobbitCoinEnd += 20;
							}
						}
					}
				});
			}
		}
	}
    
	private void status(Pane pane, Creature creature, ArrayList<ImageView> HobbitHP)    //关卡中打开的状态窗格
	{
		try
		{
			Pane root = new Pane();
			Stage statusStage = new Stage();
			Scene scene = new Scene(root, 600, 400);
			statusStage.setTitle("打开该窗口时" + creature.name + "状态");
			drawRectangle(root, 550, 100, 25, 25, true, 24, null);
			ArrayList<ImageView> HPList = new ArrayList<>();
			int HPEnd = 40;
			drawRectangle(root, 550, 100, 25, 150, true, 24, null);
			ArrayList<ImageView> CoinList = new ArrayList<>();
			int CoinEnd = 40;
			String HPimagePath;
			if(creature instanceof Hobbit)    //血量方块
				HPimagePath = "HobbitHP.png";
			else
				HPimagePath = "RivalHP.png";
			if(creature.HealthPoint == 0)
				drawLabel(root, 400, 50, HPEnd, 50, 24, "（已死亡）");
			else
			{
				if(creature.HealthPoint <= 10)
					for(i = 0; i < creature.HealthPoint; i++)
					{
						HPList.add(drawImage(root, 50, 50, HPEnd, 50, true, HPimagePath));
						HPEnd += 50;
					}
				else    //画不下，以省略号代替
				{
					for(i = 0; i < 8; i++)
					{
						HPList.add(drawImage(root, 50, 50, HPEnd, 50, true, HPimagePath));
						HPEnd += 50;
					}
					HPList.add(drawImage(root, 50, 50, HPEnd, 50, true, "omission.png"));
					HPEnd += 50;
					HPList.add(drawImage(root, 50, 50, HPEnd, 50, true, HPimagePath));
				}
				if(creature instanceof Hobbit && creature.HealthPoint <= 2)
					hurtLabel = drawLabel(root, 400, 50, HPEnd, 50, 24, "（重伤）" );    //受伤状态标签
			}
			int len = creature.coin.wallet[1] * 50 + (creature.coin.wallet[0] + creature.coin.wallet[2]) * 30;    //金币方块
			if(len < 380)
			{
				for(i = 0; i < creature.coin.wallet[1]; i++)
    			{
    				CoinList.add(drawImage(root, 50, 50, CoinEnd, 175, true, "coin.png"));
    			    CoinEnd += 50;
    			}
    			for(i = 0; i < creature.coin.wallet[0]; i++)
    			{
    				CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "coin.png"));
    			    CoinEnd += 30;
    			}
    			for(i = 0; i < creature.coin.wallet[2]; i++)
    			{
    				CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "fakecoin.png"));
    			    CoinEnd += 30;
    			}
			}
			else    //画不下，以省略号代替
			{
				int[] omitCoin = new int[3];
				omitCoin[0] = omitCoin[1] = omitCoin[2] = 0;
				int dif = len - 380;
				if(creature.coin.wallet[2] > 3)
				{
					len = 30 * (creature.coin.wallet[2] - 3);
					if(len > dif)
					{
						if(dif % 30 == 0)
							omitCoin[2] = dif / 30 + 2;
						else
							omitCoin[2] = dif / 30 + 3;
						dif = 0;
					}
					else
					{
						omitCoin[2] = creature.coin.wallet[2] - 1;
					    dif -= len;
					}
				}
				if(dif != 0 && creature.coin.wallet[0] > 3)
				{
					len = 30 * (creature.coin.wallet[0] - 3);
					if(len > dif)
					{
						if(dif % 30 == 0)
							omitCoin[0] = dif / 30 + 2;
						else
							omitCoin[0] = dif / 30 + 3;
						dif = 0;
					}
					else
					{
						omitCoin[0] = creature.coin.wallet[0] - 1;
					    dif -= len;
					}
				}
				if(dif != 0)
				{
					if(dif % 50 == 0)
						omitCoin[1] = dif / 50 + 2;
					else
						omitCoin[1] = dif / 50 + 3;
					dif = 0;
				}
				for(i = 0; i < creature.coin.wallet[1] - omitCoin[1]; i++)
    			{
    				CoinList.add(drawImage(root, 50, 50, CoinEnd, 175, true, "coin.png"));
    			    CoinEnd += 50;
    			}
				if(omitCoin[1] != 0)
				{
					CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "omission.png"));
					CoinEnd += 30;
					CoinList.add(drawImage(root, 50, 50, CoinEnd, 175, true, "coin.png"));
    			    CoinEnd += 50;
				}
    			for(i = 0; i < creature.coin.wallet[0] - omitCoin[0]; i++)
    			{
    				CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "coin.png"));
    			    CoinEnd += 30;
    			}
    			if(omitCoin[0] != 0)
				{
					CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "omission.png"));
					CoinEnd += 30;
					CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "coin.png"));
    			    CoinEnd += 30;
				}
    			for(i = 0; i < creature.coin.wallet[2] - omitCoin[2]; i++)
    			{
    				CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "fakecoin.png"));
    			    CoinEnd += 30;
    			}
    			if(omitCoin[2] != 0)
				{
					CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "omission.png"));
				    CoinEnd += 30;
					CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "fakecoin.png"));
    			    CoinEnd += 30;
				}
			}
			drawLabel(root, 400, 50, CoinEnd, 175, 24, "（共计￥" + creature.coin.getValue() + "）");
			if(creature instanceof Hobbit)    //道具槽位
			{
				Label[] backpackItems = new Label[3];
				drawRectangle(root, 160, 100, 30, 275, true, 24, null);
				drawRectangle(root, 160, 100, 220, 275, true, 24, null);
				drawRectangle(root, 160, 100, 410, 275, true, 24, null);
				backpackItems[0] = drawLabel(root, 120, 55, 55, 300, 24, "道具1槽位");
				backpackItems[1] = drawLabel(root, 120, 55, 245, 300, 24, "道具2槽位");
				backpackItems[2] = drawLabel(root, 120, 55, 435, 300, 24, "道具3槽位");
				i = 0;
				for(Item item : Backpack.items)    //槽位中填充背包内的道具
				{
					root.getChildren().remove(backpackItems[i]);
					ImageView image = drawImage(root, 60, 60, 30 + i * 190, 295, true, item.imagePath);
					Label label = drawLabel(root, 100, 35, 90 + i * 190, 290, 20, item.name);
					if(item.name.equals("生命药剂"))    //生命药剂
					{
						HPmark = i;
						Button button = drawButton(root, 70, 35, 95 + HPmark * 190, 325, 20, "使用");    //添加“使用”按钮
						button.setOnAction(event ->    //使用生命药剂
						{
							creature.updateHP(2);
							for(ImageView imageView : HobbitHP)    //重新绘制主窗口上的血量
							    pane.getChildren().remove(imageView);
							HobbitHP.clear();
							int HobbitHPEnd = 25;
							if(hobbit.HealthPoint <= 14)    //一行血条
								for(i = 0; i < hobbit.HealthPoint; i++)
								{
									HobbitHP.add(drawImage(pane, 15, 30, HobbitHPEnd, 55, false, "HobbitHP.png"));
									HobbitHPEnd += 15;
								}
							else if(hobbit.HealthPoint <= 28)    //两行血条
							{
								for(i = 0; i < 14; i++)
								{
									HobbitHP.add(drawImage(pane, 15, 30, HobbitHPEnd, 55, false, "HobbitHP.png"));
									HobbitHPEnd += 15;
								}
								HobbitHPEnd = 25;
								for(i = 14; i < hobbit.HealthPoint; i++)
								{
									HobbitHP.add(drawImage(pane, 15, 30, HobbitHPEnd, 85, false, "HobbitHP.png"));
									HobbitHPEnd += 15;
								}
							}
							else    //画不下，以省略号代替
							{
								for(i = 0; i < 14; i++)
								{
									HobbitHP.add(drawImage(pane, 15, 30, HobbitHPEnd, 55, false, "HobbitHP.png"));
									HobbitHPEnd += 15;
								}
								HobbitHPEnd = 25;
								for(i = 14; i < 26; i++)
								{
									HobbitHP.add(drawImage(pane, 15, 30, HobbitHPEnd, 85, false, "HobbitHP.png"));
									HobbitHPEnd += 15;
								}
								HobbitHP.add(drawImage(pane, 15, 30, HobbitHPEnd, 90, true, "omission.png"));
								HobbitHPEnd += 15;
								HobbitHP.add(drawImage(pane, 15, 30, HobbitHPEnd, 85, false, "HobbitHP.png"));
							}
							for(ImageView imageView : HPList)    //重新绘制状态窗口上的血量
							    root.getChildren().remove(imageView);
							HPList.clear();
							int newHPEnd = 40;
							if(creature.HealthPoint <= 10)
								for(i = 0; i < creature.HealthPoint; i++)
								{
									HPList.add(drawImage(root, 50, 50, newHPEnd, 50, true, HPimagePath));
									newHPEnd += 50;
								}
							else    //画不下，以省略号代替
							{
								for(i = 0; i < 8; i++)
								{
									HPList.add(drawImage(root, 50, 50, newHPEnd, 50, true, HPimagePath));
									newHPEnd += 50;
								}
								HPList.add(drawImage(root, 50, 50, newHPEnd, 50, true, "omission.png"));
								newHPEnd += 50;
								HPList.add(drawImage(root, 50, 50, newHPEnd, 50, true, HPimagePath));
							}
							root.getChildren().remove(image);
							root.getChildren().remove(label);
							root.getChildren().remove(button);
							if(hurtLabel != null)
								root.getChildren().remove(hurtLabel);
							if(hurt != null)
								pane.getChildren().remove(hurt);
							hurtLabel = null;
							hurt = null;
							backpackItems[HPmark + 1] = drawLabel(root, 120, 50, 55 + HPmark * 190, 300, 24, "道具" + String.valueOf(HPmark + 1) + "槽位");
							Backpack.remove("生命药剂");
						});
					}
					else if(item.name.equals("暴击药剂"))    //暴击药剂
					{
						CSmark = i;
						if(item.name.equals("暴击药剂") && hobbit.criticalStrike)
							drawLabel(root, 70, 35, 100 + CSmark * 190, 320, 20, "使用中");    //添加“使用中”文本提示
						else
						{
	   						Button button = drawButton(root, 70, 35, 95 + CSmark * 190, 325, 20, "使用");    //添加“使用”按钮
							button.setOnAction(event ->
							{
	                            root.getChildren().remove(button);
								drawLabel(root, 70, 35, 100 + CSmark * 190, 320, 20, "使用中");    //添加“使用中”文本提示
								if(item.name.equals("暴击药剂"))
									hobbit.criticalStrike = true;
								else
									hobbit.dodgeAmuletProtected = true;
							});
						}
					}
					else    //闪避符咒
					{
						DAPmark = i;
						if(item.name.equals("闪避符咒") && hobbit.dodgeAmuletProtected)
							drawLabel(root, 70, 35, 100 + DAPmark * 190, 320, 20, "使用中");    //添加“使用中”文本提示
						else
						{
	   						Button button = drawButton(root, 70, 35, 95 + DAPmark * 190, 325, 20, "使用");    //添加“使用”按钮
							button.setOnAction(event ->
							{
	                            root.getChildren().remove(button);
								drawLabel(root, 70, 35, 100 + DAPmark * 190, 320, 20, "使用中");    //添加“使用中”文本提示
								if(item.name.equals("暴击药剂"))
									hobbit.criticalStrike = true;
								else
									hobbit.dodgeAmuletProtected = true;
							});
						}
					}
					++i;
				}
			}
			statusStage.setScene(scene);
			statusStage.show();
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	
	private void finalStatus(Creature creature)    //结束界面打开的状态窗格
	{
		try
		{
			Pane root = new Pane();
			Stage statusStage = new Stage();
			Scene scene = new Scene(root, 600, 400);
			statusStage.setTitle("打开该窗口时" + creature.name + "状态");
			drawRectangle(root, 550, 100, 25, 25, true, 24, null);
			ArrayList<ImageView> HPList = new ArrayList<>();
			int HPEnd = 40;
			drawRectangle(root, 550, 100, 25, 150, true, 24, null);
			ArrayList<ImageView> CoinList = new ArrayList<>();
			int CoinEnd = 40;
			String HPimagePath;
			if(creature instanceof Hobbit)    //血量方块
				HPimagePath = "HobbitHP.png";
			else
				HPimagePath = "RivalHP.png";
			if(creature.HealthPoint == 0)
				drawLabel(root, 400, 50, HPEnd, 50, 24, "（已死亡）");
			else
			{
				if(creature.HealthPoint <= 10)
					for(i = 0; i < creature.HealthPoint; i++)
					{
						HPList.add(drawImage(root, 50, 50, HPEnd, 50, true, HPimagePath));
						HPEnd += 50;
					}
				else    //画不下，以省略号代替
				{
					for(i = 0; i < 8; i++)
					{
						HPList.add(drawImage(root, 50, 50, HPEnd, 50, true, HPimagePath));
						HPEnd += 50;
					}
					HPList.add(drawImage(root, 50, 50, HPEnd, 50, true, "omission.png"));
					HPEnd += 50;
					HPList.add(drawImage(root, 50, 50, HPEnd, 50, true, HPimagePath));
				}
				if(creature instanceof Hobbit && creature.HealthPoint <= 2)    //受伤状态标签
					hurt = drawLabel(root, 400, 50, HPEnd, 50, 24, "（重伤）" );
			}
			int len = creature.coin.wallet[1] * 50 + (creature.coin.wallet[0] + creature.coin.wallet[2]) * 30;    //金币方块
			if(len < 380)
			{
				for(i = 0; i < creature.coin.wallet[1]; i++)
    			{
    				CoinList.add(drawImage(root, 50, 50, CoinEnd, 175, true, "coin.png"));
    			    CoinEnd += 50;
    			}
    			for(i = 0; i < creature.coin.wallet[0]; i++)
    			{
    				CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "coin.png"));
    			    CoinEnd += 30;
    			}
    			for(i = 0; i < creature.coin.wallet[2]; i++)
    			{
    				CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "fakecoin.png"));
    			    CoinEnd += 30;
    			}
			}
			else    //画不下，以省略号代替
			{
				int[] omitCoin = new int[3];
				omitCoin[0] = omitCoin[1] = omitCoin[2] = 0;
				int dif = len - 380;
				if(creature.coin.wallet[2] > 3)
				{
					len = 30 * (creature.coin.wallet[2] - 3);
					if(len > dif)
					{
						if(dif % 30 == 0)
							omitCoin[2] = dif / 30 + 2;
						else
							omitCoin[2] = dif / 30 + 3;
						dif = 0;
					}
					else
					{
						omitCoin[2] = creature.coin.wallet[2] - 1;
					    dif -= len;
					}
				}
				if(dif != 0 && creature.coin.wallet[0] > 3)
				{
					len = 30 * (creature.coin.wallet[0] - 3);
					if(len > dif)
					{
						if(dif % 30 == 0)
							omitCoin[0] = dif / 30 + 2;
						else
							omitCoin[0] = dif / 30 + 3;
						dif = 0;
					}
					else
					{
						omitCoin[0] = creature.coin.wallet[0] - 1;
					    dif -= len;
					}
				}
				if(dif != 0)
				{
					if(dif % 50 == 0)
						omitCoin[1] = dif / 50 + 2;
					else
						omitCoin[1] = dif / 50 + 3;
					dif = 0;
				}
				for(i = 0; i < creature.coin.wallet[1] - omitCoin[1]; i++)
    			{
    				CoinList.add(drawImage(root, 50, 50, CoinEnd, 175, true, "coin.png"));
    			    CoinEnd += 50;
    			}
				if(omitCoin[1] != 0)
				{
					CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "omission.png"));
					CoinEnd += 30;
					CoinList.add(drawImage(root, 50, 50, CoinEnd, 175, true, "coin.png"));
    			    CoinEnd += 50;
				}
    			for(i = 0; i < creature.coin.wallet[0] - omitCoin[0]; i++)
    			{
    				CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "coin.png"));
    			    CoinEnd += 30;
    			}
    			if(omitCoin[0] != 0)
				{
					CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "omission.png"));
					CoinEnd += 30;
					CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "coin.png"));
    			    CoinEnd += 30;
				}
    			for(i = 0; i < creature.coin.wallet[2] - omitCoin[2]; i++)
    			{
    				CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "fakecoin.png"));
    			    CoinEnd += 30;
    			}
    			if(omitCoin[2] != 0)
				{
					CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "omission.png"));
				    CoinEnd += 30;
					CoinList.add(drawImage(root, 30, 30, CoinEnd, 185, true, "fakecoin.png"));
    			    CoinEnd += 30;
				}
			}
			drawLabel(root, 400, 50, CoinEnd, 175, 24, "（共计￥" + creature.coin.getValue() + "）");
			if(creature instanceof Hobbit)    //道具槽位
			{
				Label[] backpackItems = new Label[3];
				drawRectangle(root, 160, 100, 30, 275, true, 24, null);
				drawRectangle(root, 160, 100, 220, 275, true, 24, null);
				drawRectangle(root, 160, 100, 410, 275, true, 24, null);
				backpackItems[0] = drawLabel(root, 120, 55, 55, 300, 24, "道具1槽位");
				backpackItems[1] = drawLabel(root, 120, 55, 245, 300, 24, "道具2槽位");
				backpackItems[2] = drawLabel(root, 120, 55, 435, 300, 24, "道具3槽位");
				i = 0;
				for(Item item : Backpack.items)
				{
					root.getChildren().remove(backpackItems[i]);
					drawImage(root, 60, 60, 30 + i * 190, 295, true, item.imagePath);
					drawLabel(root, 100, 35, 90 + i * 190, 310, 20, item.name);
					++i;
				}
			}
			statusStage.setScene(scene);    //取消“使用”按钮或“使用中”标签
			statusStage.show();
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}

	private void enterLevel(Stage primaryStage)    //关卡
	{
		try
		{
		    Pane root = new Pane();
			Scene levelScene = new Scene(root, stageWidth, stageHeight);
			primaryStage.setScene(levelScene);
			String levelInfo = "第" + levelnum + "关";    //关卡开头
			if(levelnum < levelType.size() && levelType.get(levelnum - 1) == LevelType.BonusLevel)
				levelInfo += "[奖励关卡]";
			drawRectangle(root, 250, 50, stageWidth / 2 - 125, 50, false, 16, levelInfo);
			Button showShop = drawButton(root, 250, 50, stageWidth / 2 - 125, 130, 16, "查看商店");
			if(!hobbit.alive)
				showShop.setVisible(false);    //霍比特人存活时展示查看商店选项
			ImageView coinImage;    //绘制金币或宝箱图像
			if(levelType.get(levelnum - 1) == LevelType.BonusLevel)
			    coinImage = drawImage(root, 200, 100, stageWidth / 2 - 45, 215, true, "bonus.png");
			else
				coinImage = drawImage(root, 200, 100, stageWidth / 2 - 45, 225, true, "coin.png");
			drawRectangle(root, 250, 75, stageWidth / 2 - 125, 350, false, 16, null);
			drawLabel(root, 200, 50, stageWidth / 2 - 70, 365, 16, "目的地：" + destination + "\n  剩余关卡数：" + String.valueOf(levelNum - levelnum));
			ArrayList<ImageView> HobbitHP = new ArrayList<>();
			int HobbitHPEnd = 25;
			ArrayList<ImageView> HobbitCoin = new ArrayList<>();
			int HobbitCoinEnd = 25;
			ArrayList<ImageView> RivalHP = new ArrayList<>();
			int RivalHPEnd = stageWidth / 2 + 125 + 40;
			ArrayList<ImageView> RivalCoin = new ArrayList<>();
			int RivalCoinEnd = stageWidth / 2 + 125 + 40;
			Button hobbitStatus = drawButton(root, 220, 130, HobbitHPEnd - 5, 50, 16, null);
			hobbitStatus.toBack();
			hobbitStatus.setOnAction(event -> status(root, hobbit, HobbitHP));    //霍比特人状态窗口按钮
			if(hobbit.HealthPoint <= 14)    //绘制血量    //一行血条
				for(i = 0; i < hobbit.HealthPoint; i++)
				{
					HobbitHP.add(drawImage(root, 15, 30, HobbitHPEnd, 55, false, "HobbitHP.png"));
					HobbitHPEnd += 15;
				}
			else if(hobbit.HealthPoint <= 28)    //两行血条
			{
				for(i = 0; i < 14; i++)
				{
					HobbitHP.add(drawImage(root, 15, 30, HobbitHPEnd, 55, false, "HobbitHP.png"));
					HobbitHPEnd += 15;
				}
				HobbitHPEnd = 25;
				for(i = 14; i < hobbit.HealthPoint; i++)
				{
					HobbitHP.add(drawImage(root, 15, 30, HobbitHPEnd, 85, false, "HobbitHP.png"));
					HobbitHPEnd += 15;
				}
			}
			else    //画不下，以省略号代替
			{
				for(i = 0; i < 14; i++)
				{
					HobbitHP.add(drawImage(root, 15, 30, HobbitHPEnd, 55, false, "HobbitHP.png"));
					HobbitHPEnd += 15;
				}
				HobbitHPEnd = 25;
				for(i = 14; i < 26; i++)
				{
					HobbitHP.add(drawImage(root, 15, 30, HobbitHPEnd, 85, false, "HobbitHP.png"));
					HobbitHPEnd += 15;
				}
				HobbitHP.add(drawImage(root, 15, 30, HobbitHPEnd, 90, true, "omission.png"));
				HobbitHPEnd += 15;
				HobbitHP.add(drawImage(root, 15, 30, HobbitHPEnd, 85, false, "HobbitHP.png"));
			}
			if(hobbit.HealthPoint <= 2 && hobbit.alive)    //绘制受伤状态标签
				hurt = drawLabel(root, 60, 30, HobbitHPEnd, 55, 12, "（重伤）" );
			else
				hurt = null;
			int len = hobbit.coin.wallet[1] * 30 + (hobbit.coin.wallet[0] + hobbit.coin.wallet[2]) * 20;    //绘制金币
			if(len < 210)
			{
				for(i = 0; i < hobbit.coin.wallet[1]; i++)
    			{
    				HobbitCoin.add(drawImage(root, 30, 30, HobbitCoinEnd, 130, true, "coin.png"));
    			    HobbitCoinEnd += 30;
    			}
    			for(i = 0; i < hobbit.coin.wallet[0]; i++)
    			{
    				HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "coin.png"));
    			    HobbitCoinEnd += 20;
    			}
    			for(i = 0; i < hobbit.coin.wallet[2]; i++)
    			{
    				HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "fakecoin.png"));
    			    HobbitCoinEnd += 20;
    			}
			}
			else    //画不下，以省略号代替
			{
				int[] omitCoin = new int[3];
				omitCoin[0] = omitCoin[1] = omitCoin[2] = 0;
				int dif = len - 210;
				if(hobbit.coin.wallet[2] > 3)
				{
					len = 20 * (hobbit.coin.wallet[2] - 3);
					if(len > dif)
					{
						if(dif % 20 == 0)
							omitCoin[2] = dif / 20 + 2;
						else
							omitCoin[2] = dif / 20 + 3;
						dif = 0;
					}
					else
					{
						omitCoin[2] = hobbit.coin.wallet[2] - 1;
					    dif -= len;
					}
				}
				if(dif != 0 && hobbit.coin.wallet[0] > 3)
				{
					len = 20 * (hobbit.coin.wallet[0] - 3);
					if(len > dif)
					{
						if(dif % 20 == 0)
							omitCoin[0] = dif / 20 + 2;
						else
							omitCoin[0] = dif / 20 + 3;
						dif = 0;
					}
					else
					{
						omitCoin[0] = hobbit.coin.wallet[0] - 1;
					    dif -= len;
					}
				}
				if(dif != 0)
				{
					if(dif % 30 == 0)
						omitCoin[1] = dif / 30 + 2;
					else
						omitCoin[1] = dif / 30 + 3;
					dif = 0;
				}
				for(i = 0; i < hobbit.coin.wallet[1] - omitCoin[1]; i++)
    			{
    				HobbitCoin.add(drawImage(root, 30, 30, HobbitCoinEnd, 130, true, "coin.png"));
    			    HobbitCoinEnd += 30;
    			}
				if(omitCoin[1] != 0)
				{
					HobbitCoin.add(drawImage(root, 30, 30, HobbitCoinEnd, 130, true, "omission.png"));
					HobbitCoinEnd += 30;
					HobbitCoin.add(drawImage(root, 30, 30, HobbitCoinEnd, 130, true, "coin.png"));
    			    HobbitCoinEnd += 30;
				}
    			for(i = 0; i < hobbit.coin.wallet[0] - omitCoin[0]; i++)
    			{
    				HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "coin.png"));
    			    HobbitCoinEnd += 20;
    			}
    			if(omitCoin[0] != 0)
				{
					HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "omission.png"));
					HobbitCoinEnd += 20;
					HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "coin.png"));
    			    HobbitCoinEnd += 20;
				}
    			for(i = 0; i < hobbit.coin.wallet[2] - omitCoin[2]; i++)
    			{
    				HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "fakecoin.png"));
    			    HobbitCoinEnd += 20;
    			}
    			if(omitCoin[2] != 0)
				{
					HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "omission.png"));
					HobbitCoinEnd += 20;
					HobbitCoin.add(drawImage(root, 20, 20, HobbitCoinEnd, 140, true, "fakecoin.png"));
    			    HobbitCoinEnd += 20;
				}
			}
			showShop.setOnAction(event -> openShop(root, showShop, HobbitCoin));
			Button creatureStatus = drawButton(root, 220, 130, RivalHPEnd - 5, 50, 16, null);
			creatureStatus.toBack();
			creatureStatus.setOnAction(event -> status(root, creature, HobbitHP));    //对手状态窗口按钮
			if(creature.HealthPoint <= 14)    //绘制血量    //一行血条
				for(i = 0; i < creature.HealthPoint; i++)
				{
					RivalHP.add(drawImage(root, 15, 30, RivalHPEnd, 55, false, "RivalHP.png"));
					RivalHPEnd += 15;
				}
			else if(creature.HealthPoint <= 28)    //两行血条
			{
				for(i = 0; i < 14; i++)
				{
					RivalHP.add(drawImage(root, 15, 30, RivalHPEnd, 55, false, "RivalHP.png"));
					RivalHPEnd += 15;
				}
				RivalHPEnd = stageWidth / 2 + 125 + 40;
				for(i = 14; i < creature.HealthPoint; i++)
				{
					RivalHP.add(drawImage(root, 15, 30, RivalHPEnd, 85, false, "RivalHP.png"));
					RivalHPEnd += 15;
				}
			}
			else    //画不下，以省略号代替
			{
				for(i = 0; i < 14; i++)
				{
					RivalHP.add(drawImage(root, 15, 30, RivalHPEnd, 55, false, "RivalHP.png"));
					RivalHPEnd += 15;
				}
				RivalHPEnd = stageWidth / 2 + 125 + 40;
				for(i = 14; i < 26; i++)
				{
					RivalHP.add(drawImage(root, 15, 30, RivalHPEnd, 85, false, "RivalHP.png"));
					RivalHPEnd += 15;
				}
				RivalHP.add(drawImage(root, 15, 30, RivalHPEnd, 90, true, "omission.png"));
				RivalHPEnd += 15;
				RivalHP.add(drawImage(root, 15, 30, RivalHPEnd, 85, false, "RivalHP.png"));
			}
			len = creature.coin.wallet[1] * 30 + (creature.coin.wallet[0] + creature.coin.wallet[2]) * 20;    //绘制金币
			if(len < 210)
			{
				for(i = 0; i < creature.coin.wallet[1]; i++)
    			{
    				RivalCoin.add(drawImage(root, 30, 30, RivalCoinEnd, 130, true, "coin.png"));
    			    RivalCoinEnd += 30;
    			}
    			for(i = 0; i < creature.coin.wallet[0]; i++)
    			{
    				RivalCoin.add(drawImage(root, 20, 20, RivalCoinEnd, 140, true, "coin.png"));
    			    RivalCoinEnd += 20;
    			}
    			for(i = 0; i < creature.coin.wallet[2]; i++)
    			{
    				RivalCoin.add(drawImage(root, 20, 20, RivalCoinEnd, 140, true, "fakecoin.png"));
    			    RivalCoinEnd += 20;
    			}
			}
			else    //画不下，以省略号代替
			{
				int[] omitCoin = new int[3];
				omitCoin[0] = omitCoin[1] = omitCoin[2] = 0;
				int dif = len - 210;
				if(creature.coin.wallet[2] > 3)
				{
					len = 20 * (creature.coin.wallet[2] - 3);
					if(len > dif)
					{
						if(dif % 20 == 0)
							omitCoin[2] = dif / 20 + 2;
						else
							omitCoin[2] = dif / 20 + 3;
						dif = 0;
					}
					else
					{
						omitCoin[2] = creature.coin.wallet[2] - 1;
					    dif -= len;
					}
				}
				if(dif != 0 && creature.coin.wallet[0] > 3)
				{
					len = 20 * (creature.coin.wallet[0] - 3);
					if(len > dif)
					{
						if(dif % 20 == 0)
							omitCoin[0] = dif / 20 + 2;
						else
							omitCoin[0] = dif / 20 + 3;
						dif = 0;
					}
					else
					{
						omitCoin[0] = creature.coin.wallet[0] - 1;
					    dif -= len;
					}
				}
				if(dif != 0)
				{
					if(dif % 30 == 0)
						omitCoin[1] = dif / 30 + 2;
					else
						omitCoin[1] = dif / 30 + 3;
					dif = 0;
				}
				for(i = 0; i < creature.coin.wallet[1] - omitCoin[1]; i++)
    			{
    				RivalCoin.add(drawImage(root, 30, 30, RivalCoinEnd, 130, true, "coin.png"));
    			    RivalCoinEnd += 30;
    			}
				if(omitCoin[1] != 0)
				{
					RivalCoin.add(drawImage(root, 30, 30, RivalCoinEnd, 130, true, "omission.png"));
					RivalCoinEnd += 30;
					RivalCoin.add(drawImage(root, 30, 30, RivalCoinEnd, 130, true, "coin.png"));
    			    RivalCoinEnd += 30;
				}
    			for(i = 0; i < creature.coin.wallet[0] - omitCoin[0]; i++)
    			{
    				RivalCoin.add(drawImage(root, 20, 20, RivalCoinEnd, 140, true, "coin.png"));
    			    RivalCoinEnd += 20;
    			}
    			if(omitCoin[0] != 0)
				{
					RivalCoin.add(drawImage(root, 20, 20, RivalCoinEnd, 140, true, "omission.png"));
					RivalCoinEnd += 20;
					RivalCoin.add(drawImage(root, 20, 20, RivalCoinEnd, 140, true, "coin.png"));
    			    RivalCoinEnd += 20;
				}
    			for(i = 0; i < creature.coin.wallet[2] - omitCoin[2]; i++)
    			{
    				RivalCoin.add(drawImage(root, 20, 20, RivalCoinEnd, 140, true, "fakecoin.png"));
    			    RivalCoinEnd += 20;
    			}
    			if(omitCoin[2] != 0)
				{
					RivalCoin.add(drawImage(root, 20, 20, RivalCoinEnd, 140, true, "omission.png"));
					RivalCoinEnd += 20;
					RivalCoin.add(drawImage(root, 20, 20, RivalCoinEnd, 140, true, "fakecoin.png"));
    			    RivalCoinEnd += 20;
				}
			}
			drawImage(root, 125, 125, 75, 185, true, hobbit.imagePath);    //绘制霍比特人图案与名称
			drawLabel(root, 150, 50, 105, 300, 16, hobbit.name);
			drawImage(root, 125, 125, stageWidth - 200, 185, true, creature.imagePath);    //绘制对手图案与名称
			drawLabel(root, 150, 50, stageWidth - 150, 300, 16, creature.name);
			if(levelType.get(levelnum - 1) == LevelType.NormalLevel)    //普通关卡
			{
				if(hobbit.alive)
				{
					Button Fight = drawButton(root, 100, 50, 80, 375, 16, "开始战斗");    //霍比特人存活状态下绘制开始战斗按钮
					level = new NormalLevel();
					Fight.setOnAction(event ->    //开始战斗
					{
						((NormalLevel)level).fight(hobbit, creature, levelNum);
						if(NormalLevel.fought)    //制作提示金币真假与战斗结果的弹窗
						{
							Alert alert = new Alert(Alert.AlertType.INFORMATION);
							alert.setTitle("战斗结束");
							alert.setHeaderText(null);
							alert.setContentText(creature.fightResult);
							alert.showAndWait();
						}
						else
						{
							Alert alert = new Alert(Alert.AlertType.INFORMATION);
							alert.setTitle(null);
							alert.setHeaderText(null);
							alert.setContentText(creature.fightResult);
							alert.showAndWait();
						}
	                    root.getChildren().remove(Fight);    //移除开始战斗按钮
	                    if(!hobbit.alive || !creature.alive || levelnum == levelNum)    //绘制结束游戏或下一关的按钮
	                    {
	                    	next = drawButton(root, 100, 50, stageWidth - 180, 375, 16, "结束游戏");
	                        end = true;
	                    }
	                    else
	                    {
	                    	next = drawButton(root, 100, 50, stageWidth - 180, 375, 16, "下一关");
	                        end = false;
	                    }
	                    root.getChildren().remove(coinImage);    //移除金币图案
	                    for(ImageView image : HobbitHP)
	                    	root.getChildren().remove(image);
	                    ArrayList<ImageView> newHobbitHP = new ArrayList<>();
	        			int newHobbitHPEnd = 25;
	        			ArrayList<ImageView> newHobbitCoin = new ArrayList<>();
	        			int newHobbitCoinEnd = 25;
	        			ArrayList<ImageView> newRivalHP = new ArrayList<>();
	        			int newRivalHPEnd = stageWidth / 2 + 125 + 40;
	        			ArrayList<ImageView> newRivalCoin = new ArrayList<>();
	        			int newRivalCoinEnd = stageWidth / 2 + 125 + 40;
	        			for(ImageView image : HobbitHP)
	                    	root.getChildren().remove(image);
	        			for(ImageView image : HobbitCoin)
	        				root.getChildren().remove(image);
	        		    for(ImageView image : RivalHP)
	                    	root.getChildren().remove(image);
	        			for(ImageView image : RivalCoin)
	        				root.getChildren().remove(image);
	        			if(hobbit.HealthPoint <= 14)    //重新绘制血量    //一行血条
	        				for(i = 0; i < hobbit.HealthPoint; i++)
	        				{
	        					newHobbitHP.add(drawImage(root, 15, 30, newHobbitHPEnd, 55, false, "HobbitHP.png"));
	        					newHobbitHPEnd += 15;
	        				}
	        			else if(hobbit.HealthPoint <= 28)    //两行血条
	        			{
	        				for(i = 0; i < 14; i++)
	        				{
	        					newHobbitHP.add(drawImage(root, 15, 30, newHobbitHPEnd, 55, false, "HobbitHP.png"));
	        					newHobbitHPEnd += 15;
	        				}
	        				newHobbitHPEnd = 25;
	        				for(i = 14; i < hobbit.HealthPoint; i++)
	        				{
	        					newHobbitHP.add(drawImage(root, 15, 30, newHobbitHPEnd, 85, false, "HobbitHP.png"));
	        					newHobbitHPEnd += 15;
	        				}
	        			}
	        			else    //画不下，以省略号代替
	        			{
	        				for(i = 0; i < 14; i++)
	        				{
	        					newHobbitHP.add(drawImage(root, 15, 30, newHobbitHPEnd, 55, false, "HobbitHP.png"));
	        					newHobbitHPEnd += 15;
	        				}
	        				newHobbitHPEnd = 25;
	        				for(i = 14; i < 26; i++)
	        				{
	        					newHobbitHP.add(drawImage(root, 15, 30, newHobbitHPEnd, 85, false, "HobbitHP.png"));
	        					newHobbitHPEnd += 15;
	        				}
	        				newHobbitHP.add(drawImage(root, 15, 30, newHobbitHPEnd, 90, true, "omission.png"));
	        				newHobbitHPEnd += 15;
	        				newHobbitHP.add(drawImage(root, 15, 30, newHobbitHPEnd, 85, false, "HobbitHP.png"));
	        			}
	        			if(hobbit.HealthPoint <= 2 && hobbit.alive)    //重新判定并绘制受伤状态标签
	        				hurt = drawLabel(root, 60, 30, newHobbitHPEnd, 55, 12, "（重伤）");
	        			int newlen = hobbit.coin.wallet[1] * 30 + (hobbit.coin.wallet[0] + hobbit.coin.wallet[2]) * 20;    //重新绘制金币
	        			if(newlen < 210)
	        			{
	        				for(i = 0; i < hobbit.coin.wallet[1]; i++)
		        			{
		        				newHobbitCoin.add(drawImage(root, 30, 30, newHobbitCoinEnd, 130, true, "coin.png"));
		        			    newHobbitCoinEnd += 30;
		        			}
		        			for(i = 0; i < hobbit.coin.wallet[0]; i++)
		        			{
		        				newHobbitCoin.add(drawImage(root, 20, 20, newHobbitCoinEnd, 140, true, "coin.png"));
		        			    newHobbitCoinEnd += 20;
		        			}
		        			for(i = 0; i < hobbit.coin.wallet[2]; i++)
		        			{
		        				newHobbitCoin.add(drawImage(root, 20, 20, newHobbitCoinEnd, 140, true, "fakecoin.png"));
		        			    newHobbitCoinEnd += 20;
		        			}
	        			}
	        			else    //画不下，以省略号代替
	        			{
	        				int[] omitCoin = new int[3];
	        				omitCoin[0] = omitCoin[1] = omitCoin[2] = 0;
	        				int dif = newlen - 210;
	        				if(hobbit.coin.wallet[2] > 3)
	        				{
	        					newlen = 20 * (hobbit.coin.wallet[2] - 3);
	        					if(newlen > dif)
	        					{
	        						if(dif % 20 == 0)
	        							omitCoin[2] = dif / 20 + 2;
	        						else
	        							omitCoin[2] = dif / 20 + 3;
	        						dif = 0;
	        					}
	        					else
	        					{
	        						omitCoin[2] = hobbit.coin.wallet[2] - 1;
	        					    dif -= newlen;
	        					}
	        				}
	        				if(dif != 0 && hobbit.coin.wallet[0] > 3)
	        				{
	        					newlen = 20 * (hobbit.coin.wallet[0] - 3);
	        					if(newlen > dif)
	        					{
	        						if(dif % 20 == 0)
	        							omitCoin[0] = dif / 20 + 2;
	        						else
	        							omitCoin[0] = dif / 20 + 3;
	        						dif = 0;
	        					}
	        					else
	        					{
	        						omitCoin[0] = hobbit.coin.wallet[0] - 1;
	        					    dif -= newlen;
	        					}
	        				}
	        				if(dif != 0)
	        				{
	        					if(dif % 30 == 0)
        							omitCoin[1] = dif / 30 + 2;
        						else
        							omitCoin[1] = dif / 30 + 3;
        						dif = 0;
	        				}
	        				for(i = 0; i < hobbit.coin.wallet[1] - omitCoin[1]; i++)
		        			{
		        				newHobbitCoin.add(drawImage(root, 30, 30, newHobbitCoinEnd, 130, true, "coin.png"));
		        			    newHobbitCoinEnd += 30;
		        			}
	        				if(omitCoin[1] != 0)
	        				{
	        					newHobbitCoin.add(drawImage(root, 30, 30, newHobbitCoinEnd, 130, true, "omission.png"));
	        					newHobbitCoinEnd += 30;
	        					newHobbitCoin.add(drawImage(root, 30, 30, newHobbitCoinEnd, 130, true, "coin.png"));
		        			    newHobbitCoinEnd += 30;
	        				}
		        			for(i = 0; i < hobbit.coin.wallet[0] - omitCoin[0]; i++)
		        			{
		        				newHobbitCoin.add(drawImage(root, 20, 20, newHobbitCoinEnd, 140, true, "coin.png"));
		        			    newHobbitCoinEnd += 20;
		        			}
		        			if(omitCoin[0] != 0)
	        				{
	        					newHobbitCoin.add(drawImage(root, 20, 20, newHobbitCoinEnd, 140, true, "omission.png"));
	        					newHobbitCoinEnd += 20;
	        					newHobbitCoin.add(drawImage(root, 20, 20, newHobbitCoinEnd, 140, true, "coin.png"));
		        			    newHobbitCoinEnd += 20;
	        				}
		        			for(i = 0; i < hobbit.coin.wallet[2] - omitCoin[2]; i++)
		        			{
		        				newHobbitCoin.add(drawImage(root, 20, 20, newHobbitCoinEnd, 140, true, "fakecoin.png"));
		        			    newHobbitCoinEnd += 20;
		        			}
		        			if(omitCoin[2] != 0)
	        				{
	        					newHobbitCoin.add(drawImage(root, 20, 20, newHobbitCoinEnd, 140, true, "omission.png"));
	        					newHobbitCoinEnd += 20;
	        					newHobbitCoin.add(drawImage(root, 20, 20, newHobbitCoinEnd, 140, true, "fakecoin.png"));
		        			    newHobbitCoinEnd += 20;
	        				}
	        			}
	        			if(creature.HealthPoint <= 14)    //重新绘制血量    //一行血条
	        				for(i = 0; i < creature.HealthPoint; i++)
	        				{
	        					newRivalHP.add(drawImage(root, 15, 30, newRivalHPEnd, 55, false, "RivalHP.png"));
	        					newRivalHPEnd += 15;
	        				}
	        			else if(creature.HealthPoint <= 28)    //两行血条
	        			{
	        				for(i = 0; i < 14; i++)
	        				{
	        					newRivalHP.add(drawImage(root, 15, 30, newRivalHPEnd, 55, false, "RivalHP.png"));
	        					newRivalHPEnd += 15;
	        				}
	        				newRivalHPEnd = stageWidth / 2 + 125 + 40;
	        				for(i = 14; i < creature.HealthPoint; i++)
	        				{
	        					newRivalHP.add(drawImage(root, 15, 30, newRivalHPEnd, 85, false, "RivalHP.png"));
	        					newRivalHPEnd += 15;
	        				}
	        			}
	        			else    //画不下，以省略号代替
	        			{
	        				for(i = 0; i < 14; i++)
	        				{
	        					newRivalHP.add(drawImage(root, 15, 30, newRivalHPEnd, 55, false, "RivalHP.png"));
	        					newRivalHPEnd += 15;
	        				}
	        				newRivalHPEnd = stageWidth / 2 + 125 + 40;
	        				for(i = 14; i < 26; i++)
	        				{
	        					newRivalHP.add(drawImage(root, 15, 30, newRivalHPEnd, 85, false, "RivalHP.png"));
	        					newRivalHPEnd += 15;
	        				}
	        				newRivalHP.add(drawImage(root, 15, 30, newRivalHPEnd, 90, true, "omission.png"));
	        				newRivalHPEnd += 15;
	        				newRivalHP.add(drawImage(root, 15, 30, newRivalHPEnd, 85, false, "RivalHP.png"));
	        			}
	        			newlen = creature.coin.wallet[1] * 30 + (creature.coin.wallet[0] + creature.coin.wallet[2]) * 20;
	        			if(newlen < 210)
	        			{
	        				for(i = 0; i < creature.coin.wallet[1]; i++)
		        			{
		        				newRivalCoin.add(drawImage(root, 30, 30, newRivalCoinEnd, 130, true, "coin.png"));
		        			    newRivalCoinEnd += 30;
		        			}
		        			for(i = 0; i < creature.coin.wallet[0]; i++)
		        			{
		        				newRivalCoin.add(drawImage(root, 20, 20, newRivalCoinEnd, 140, true, "coin.png"));
		        			    newRivalCoinEnd += 20;
		        			}
		        			for(i = 0; i < creature.coin.wallet[2]; i++)
		        			{
		        				newRivalCoin.add(drawImage(root, 20, 20, newRivalCoinEnd, 140, true, "fakecoin.png"));
		        			    newRivalCoinEnd += 20;
		        			}
	        			}
	        			else
	        			{
	        				int[] omitCoin = new int[3];
	        				omitCoin[0] = omitCoin[1] = omitCoin[2] = 0;
	        				int dif = newlen - 210;
	        				if(creature.coin.wallet[2] > 3)
	        				{
	        					newlen = 20 * (creature.coin.wallet[2] - 3);
	        					if(newlen > dif)
	        					{
	        						if(dif % 20 == 0)
	        							omitCoin[2] = dif / 20 + 2;
	        						else
	        							omitCoin[2] = dif / 20 + 3;
	        						dif = 0;
	        					}
	        					else
	        					{
	        						omitCoin[2] = creature.coin.wallet[2] - 1;
	        					    dif -= newlen;
	        					}
	        				}
	        				if(dif != 0 && creature.coin.wallet[0] > 3)
	        				{
	        					newlen = 20 * (creature.coin.wallet[0] - 3);
	        					if(newlen > dif)
	        					{
	        						if(dif % 20 == 0)
	        							omitCoin[0] = dif / 20 + 2;
	        						else
	        							omitCoin[0] = dif / 20 + 3;
	        						dif = 0;
	        					}
	        					else
	        					{
	        						omitCoin[0] = creature.coin.wallet[0] - 1;
	        					    dif -= newlen;
	        					}
	        				}
	        				if(dif != 0)
	        				{
	        					if(dif % 30 == 0)
        							omitCoin[1] = dif / 30 + 2;
        						else
        							omitCoin[1] = dif / 30 + 3;
        						dif = 0;
	        				}
	        				for(i = 0; i < creature.coin.wallet[1] - omitCoin[1]; i++)
		        			{
		        				newRivalCoin.add(drawImage(root, 30, 30, newRivalCoinEnd, 130, true, "coin.png"));
		        			    newRivalCoinEnd += 30;
		        			}
	        				if(omitCoin[1] != 0)
	        				{
	        					newRivalCoin.add(drawImage(root, 30, 30, newRivalCoinEnd, 130, true, "omission.png"));
	        					newRivalCoinEnd += 30;
	        					newRivalCoin.add(drawImage(root, 30, 30, newRivalCoinEnd, 130, true, "coin.png"));
		        			    newRivalCoinEnd += 30;
	        				}
		        			for(i = 0; i < creature.coin.wallet[0] - omitCoin[0]; i++)
		        			{
		        				newRivalCoin.add(drawImage(root, 20, 20, newRivalCoinEnd, 140, true, "coin.png"));
		        			    newRivalCoinEnd += 20;
		        			}
		        			if(omitCoin[0] != 0)
	        				{
	        					newRivalCoin.add(drawImage(root, 20, 20, newRivalCoinEnd, 140, true, "omission.png"));
	        					newRivalCoinEnd += 20;
	        					newRivalCoin.add(drawImage(root, 20, 20, newRivalCoinEnd, 140, true, "coin.png"));
		        			    newRivalCoinEnd += 20;
	        				}
		        			for(i = 0; i < creature.coin.wallet[2] - omitCoin[2]; i++)
		        			{
		        				newRivalCoin.add(drawImage(root, 20, 20, newRivalCoinEnd, 140, true, "fakecoin.png"));
		        			    newRivalCoinEnd += 20;
		        			}
		        			if(omitCoin[2] != 0)
	        				{
	        					newRivalCoin.add(drawImage(root, 20, 20, newRivalCoinEnd, 140, true, "omission.png"));
	        					newRivalCoinEnd += 20;
	        					newRivalCoin.add(drawImage(root, 20, 20, newRivalCoinEnd, 140, true, "fakecoin.png"));
		        			    newRivalCoinEnd += 20;
	        				}
	        			}
	        			hobbitStatus.setOnAction(newevent -> status(root, hobbit, newHobbitHP));
	        			creatureStatus.setOnAction(newevent -> status(root, creature, newRivalHP));
	        			showShop.setOnAction(buyEvent ->     //重新设置查看商店按钮触发结果
	        			{
	        			    openShop(root, showShop, newHobbitCoin);
	        			});
	        			if(!hobbit.alive)    //霍比特人战死，则查看商店按钮消失
	        				root.getChildren().remove(showShop);
	        			next.setOnAction(innerEvent ->
	        			{
	        				if(hobbit.alive && creature.alive)
	        				    level.endLevel(hobbit, creature);
	        				if(!end)
	        				{
	        					++levelnum;
	        					enterLevel(primaryStage);    //游戏未结束，进入下一关
	        				}
	        				else
	        				{
	        					++levelnum;
	        				    showResult(primaryStage);    //游戏结束，进入结束界面
	        				}
	        			});
					});
				}
				else    //霍比特人死亡，直接结束
				{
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
	                next = drawButton(root, 100, 50, stageWidth - 180, 375, 16, "结束游戏");
                    end = true;
				}
			}
			else    //奖励关卡
			{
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
                if(!hobbit.alive || !creature.alive || levelnum == levelNum)    //直接绘制结束游戏或下一关按钮
                {
                	next = drawButton(root, 100, 50, stageWidth - 180, 375, 16, "结束游戏");
                    end = true;
                }
                else
                {
                	next = drawButton(root, 100, 50, stageWidth - 180, 375, 16, "下一关");
                    end = false;
                }
				level = new BonusLevel();
				if(hobbit.alive)
				{
					hurt = null;
					hurtLabel = null;
				}
			}
			next.setOnAction(event ->
			{
				if(hobbit.alive)
    				level.endLevel(hobbit, creature);
				if(!end)
				{
					++levelnum;
					enterLevel(primaryStage);    //进入下一关
				}
				else
				    showResult(primaryStage);    //进入结束界面
			});
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	
	private void showResult(Stage primaryStage)    //结束界面
	{
		for(i = levelnum - 1; i < levelNum; i++)
		{
			if(!hobbit.alive && creature.alive)    //霍比特人死亡但对手未死，后续关卡金币全部归对手所有
			{
				if(levelType.get(i) == LevelType.BonusLevel)
				{
					creature.coin.addCoin(CoinType.Two);
					creature.coin.addCoin(CoinType.Two);
				}
				else
					creature.coin.addCoin(coinType.get(i));
			}
			else if(hobbit.alive && !creature.alive)    //对手死亡但霍比特人未死，后续关卡金币全部归霍比特人所有
			{
				if(levelType.get(i) == LevelType.BonusLevel)
				{
					hobbit.coin.addCoin(CoinType.Two);
					hobbit.coin.addCoin(CoinType.Two);
				}
				else
					hobbit.coin.addCoin(coinType.get(i));
			}
		}
		try
		{
			Pane root = new Pane();
			Scene resultScene = new Scene(root, stageWidth, stageHeight);
			String winnerName;
			if(hobbit.alive && creature.alive)    //胜利方
				winnerName = hobbit.name;
			else
				winnerName = creature.name;
			drawRectangle(root, 400, 100, stageWidth / 2 - 200, 50, true, 24, null);
			drawLabel(root, 200, 80, stageWidth / 2 - 100, 60, 24, "目的地：" + destination + "\n获胜方：" + winnerName);
			float score;    //计算评分，以百分数表示
			try
			{
				score = (float)hobbit.coin.getValue() / totalValue * 100;
			}
			catch(ArithmeticException e)
			{
				score = 0;
			}
			String formattedScore = String.format("%.0f", score);
			drawRectangle(root, 200, 100, stageWidth / 2 - 100, 200, true, 24, "冒险者评分：" + formattedScore + "%");
			Button hobbitStage = drawButton(root, 200, 100, 50, 200, 24, "冒险者最终状态");    //霍比特人最终状态窗口按钮
			hobbitStage.setOnAction(event -> finalStatus(hobbit));
			Button creatureStage = drawButton(root, 200, 100, stageWidth - 250, 200, 24, "敌人最终状态");    //对手最终状态窗口按钮
			creatureStage.setOnAction(event -> finalStatus(creature));
			Button exit = drawButton(root, 200, 50, stageWidth / 2 - 100, 350, 16, "退出游戏");  //退出游戏按钮
			primaryStage.setScene(resultScene);
			exit.setOnAction(event ->
			{
				primaryStage.close();
				System.exit(0);
			});
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	
}