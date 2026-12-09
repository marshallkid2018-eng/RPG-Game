import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Area;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

import javax.swing.*;

public class Game extends JPanel  implements Runnable, KeyListener, MouseListener, MouseMotionListener{
	
	
	private BufferedImage back;
    private String screen;
    private ArrayList<Fighters> fighters;
	private Fighters mainFighter;
    private ArrayList<Button> backButtons;
    private ImageIcon homeScreen, gameScreen;
    private int  screenWidth, screenHeight;
    public int cameraX = 0;
    private int worldWidth = 5000;
    private ArrayList<Moves> displayedMoves;
    private Moves currentMove;
    private Queue<Enemies> enemies;
    private Boolean attackLanded = false;
    private long lastEnemyAttack = 0;
    private Moves enemyCurrentMove;
    private long lastStaminaRegen = 0;
    private Boolean enemyAttackLanded = false;
    private File saveFile;
    private Boolean win;



	
	public Game() {
		
        saveFile = new File("save.txt");

		//This is the music
		Player p = new Player();
		p.playmusic("track02.wav"); 
		
		this.addKeyListener(this);
		this.addMouseListener(this);
		this.addMouseMotionListener(this);
		new Thread(this).start();
		screen="start";
        fighters = setupFighters();
        mainFighter = fighters.get(0); // Set the first fighter as the main fighter
        backButtons = setupButtons();
        screenWidth = Toolkit.getDefaultToolkit().getScreenSize().width;
        screenHeight = Toolkit.getDefaultToolkit().getScreenSize().height;
        homeScreen = new ImageIcon("HomeScreen.png");
        gameScreen = new ImageIcon("mmaRing.png");
         // Initialize key variable
         displayedMoves = new ArrayList<Moves>();
         enemies=setEs();
        win = false;

	}

    public void createSaveFile() {

    try{
        if(saveFile.createNewFile()) {
            System.out.println("Save file created: " + saveFile.getName());
        } else{
        
            System.out.println("Save file already exists.");
        }   
    }
    catch(IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();

    }
    }


    public void readFile() {
        try{
            Scanner scanner = new Scanner(saveFile);

           if(!scanner.hasNextLine()) {
            scanner.close();
                System.out.println("Save file is empty.");
                return;
            }

            enemies.clear(); // Clear existing enemies before reading new ones

            while(scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] data = line.split(",");
                System.out.println(line);

                 if(data[0].equals("FIGHTER")){
                

                    for (Fighters fighter : fighters) {
                        if (fighter.getClass().getSimpleName().equals(data[1].trim())) {
                            mainFighter = fighter;
                            break;
                        }
                    }

                    mainFighter.setHealth(Integer.parseInt(data[2].trim()));
                    mainFighter.setStam(Integer.parseInt(data[3].trim()));
            }
            else if (data[0].equals("ENEMY")) {
               Enemies enemy = createEnemy(data[1].trim());
                if (enemy != null) {
                    enemy.setHealth(Integer.parseInt(data[2].trim()));
                    enemy.setStam(Integer.parseInt(data[3].trim()));
                    enemies.add(enemy);
                }
            }


            }
        
        
        scanner.close();}
        catch(IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

    public void writeToFile() {
        try{
            FileWriter writer = new FileWriter(saveFile);
            writer.write("FIGHTER," + mainFighter.getClass().getSimpleName() + ","  + mainFighter.getHealth() + "," + mainFighter.getStam() + "\n");
            
            for(Enemies enemy : enemies) {
                writer.write("ENEMY," + enemy.getClass().getSimpleName() + "," + enemy.getHealth() + "," + enemy.getStam() + "\n");
            }
             if(loseCheck()) {
                writer.write("You Lose!");
            }
            writer.close();
            System.out.println("Successfully wrote to the file.");
        }
        catch(IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

    public void updateCamera() {

    cameraX = mainFighter.getX()
            - screenWidth / 2;

    if (cameraX < 0) {
        cameraX = 0;
    }

    if (cameraX > worldWidth - screenWidth) {
        cameraX = worldWidth - screenWidth;
    }
}

    public ArrayList<Fighters> setupFighters() {
        ArrayList<Fighters> temp = new ArrayList<Fighters>();
        temp.add(new Ruffy(100, 600));
        temp.add(new Ilia(400, 600));
        temp.add(new Khabib(700, 600));
        temp.add(new McGregor(1000, 600));
        return temp;
    }

    private ArrayList<Button> setupButtons() {
    ArrayList<Button> list = new ArrayList<Button>();

    // Index 0: Stats screen back button -> goes to "start"
    list.add(new Button("Back", "RED", 20, 20, 100, 50, "start"));

    //index 1: confirm button -> goes to "game"
    list.add(new Button("Confirm", "GREEN", 20, 100, 100, 50, "game"));

    //index 2: game screen back button -> goes to "start"
    list.add(new Button("Back", "RED", 20, 20, 100, 50, "start"));

    
    

    return list;
}
	
	  public void run()
	   {
	   	try
	   	{
	   		while(true)
	   		{
	   		   Thread.currentThread().sleep(5);
	            repaint();
	         }
	      }catch(Exception e)
	      {
	      }
	  	}
	
	  
	  public  void paint(Graphics g){
	  
		  Graphics2D  twoDgraph= (Graphics2D)g;
		
		if(back==null)
		   back = (BufferedImage)(createImage(getWidth(),getHeight()));


		Graphics g2d = back.createGraphics();
	
		
		g2d.clearRect(0,0,getSize().width, getSize().height);
		//start coding here
		
		switch(screen) {
        case "start":
        
            drawStartScreen(g2d);
            break;
        case "stats":
            drawStatsScreen(g2d);
            break;
        case "game":
            drawGameScreen(g2d);
            
            break;
    
    
    
    }


		//do not delte this line of code, it draws everything above
		twoDgraph.drawImage(back, null, 0, 0);
		
		
		
		
		
	}

    private void drawStatsScreen(Graphics g2d) {

         g2d.drawImage(homeScreen.getImage(), 0, 0, screenWidth, screenHeight, this);
        // TODO Auto-generated method stub
      mainFighter.drawChar(g2d, screen, cameraX);

      mainFighter.drawMoves(g2d);
      g2d.setColor(Color.WHITE);
        g2d.drawString("Health: " + mainFighter.getHealth(), mainFighter.getX(), mainFighter.getY() - 10);
        g2d.drawString("Stamina: " + mainFighter.getStam(), mainFighter.getX(), mainFighter.getY() - 25);
        g2d.drawString("Speed: " + mainFighter.getSpeed(), mainFighter.getX(), mainFighter.getY() - 40);
        g2d.drawString("Damage: " + mainFighter.getDamage(), mainFighter.getX(), mainFighter.getY() - 55);

        backButtons.get(0).drawQs(g2d);
        backButtons.get(1).drawQs(g2d);
        
    }

    @Override
    public void keyTyped(KeyEvent e) {
       
    }

    @Override
    public void keyPressed(KeyEvent e) {
    int key = e.getKeyCode();

    if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
        mainFighter.setDx(5);
    } else if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
        mainFighter.setDx(-5);
    }

    if(key == KeyEvent.VK_J &&
   currentMove == null ) {

   startPlayerAttack(0);
}

    if(key == KeyEvent.VK_K &&
   currentMove == null ) {

    startPlayerAttack(1);
}
    
    if(screen.equals("game")){
    if(key == KeyEvent.VK_SPACE) {
       // enemies.remove();}
       }
    }
}

@Override
public void keyReleased(KeyEvent e) {
    int key = e.getKeyCode();

    if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D || key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
        mainFighter.setDx(0);
    }

    
}

    @Override
    public void mouseClicked(MouseEvent e) {
      //  throw new UnsupportedOperationException("Not supported yet.");
      int mx = e.getX();
    int my = e.getY();

    if ("start".equals(screen)) {
        for (Fighters fighter : fighters) {
            if (fighter.mouseCollision(mx, my)) {
                mainFighter = fighter;
                screen = "stats";
                break;
            }
        }
    } else if ("stats".equals(screen)) {
        // Check collision using your existing method on index 0
        Button statsBtn = backButtons.get(0);
        if (statsBtn.mouseCollision(mx, my)) {
            screen = statsBtn.getTargetScreen(); // Changes screen to "start"
        }
    
        // Handle game screen mouse clicks if needed
    
    
    // Confirm Character button
         Button confirmBtn = backButtons.get(1);

        if (confirmBtn.mouseCollision(mx, my)) {
        screen = confirmBtn.getTargetScreen();
        }
    } else if ("game".equals(screen)) {
        // Check collision using your existing method on index 2
        Button gameBtn = backButtons.get(2);
        if (gameBtn.mouseCollision(mx, my)) {
            screen = gameBtn.getTargetScreen(); // Changes screen to "start"
        }
    }
      
      
    }

    @Override
    public void mousePressed(MouseEvent e) {
       // throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mouseReleased(MouseEvent e) {
      //  throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        // throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mouseExited(MouseEvent e) {
        // throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        // throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        // throw new UnsupportedOperationException("Not supported yet.");
    }

    private void drawStartScreen(Graphics g2d) {
       g2d.drawImage(homeScreen.getImage(), 0, 0, screenWidth, screenHeight, this);
        g2d.setColor(Color.WHITE);
        for (Fighters fighter : fighters) {
            fighter.drawChar(g2d, screen, cameraX);
            g2d.drawString( fighter.toString(), 
            fighter.getX(), fighter.getY() - 10);
            //g2d.drawString("stam: " + fighter.getStam(), fighter.getX(),
             //fighter.getY() - 25); 
             //System.out.println("x val"+fighter.getX()+ "y val"+fighter.getY());
        }



    }

   private void drawGameScreen(Graphics g2d) {

    Graphics2D g = (Graphics2D) g2d;

    // Update game logic
   mainFighter.move();
    updateCamera();

    regenerateStamina();
    // Check attacks
    /*checkMoveCollision();*/

    double zoom = 1.0;
    g.scale(zoom, zoom);

    // Draw background
    g.drawImage(
        gameScreen.getImage(),
        -cameraX,
        0,
        worldWidth,
        screenHeight,
        this
    );

    // Always draw fighter
    // Draw either idle sprite or attack sprite

    Enemies enemy = enemies.peek();

    if(enemy != null) {
        updateEnemyAI(enemy);
        enemy.move();
        
    }

    
if(currentMove == null) {

    mainFighter.drawChar(g, screen, cameraX);


} else {

    g.drawImage(
        currentMove.getIcon(mainFighter.isFacingRight()).getImage(),
        mainFighter.getX() - cameraX,
        400,
        (int)(mainFighter.getW() * 1.5),
        (int)(mainFighter.getH() * 1.5),
        null
    );
}

    // Draw enemy if one exists
    if(enemy != null) {
        if(enemyCurrentMove == null) {
            enemy.drawEnemy(g, screen, cameraX);
        } else {
            g.drawImage(
                enemyCurrentMove.getIcon(enemy.isFacingRight()).getImage(),
                enemy.getX() - cameraX,
                enemy.getY(),
                (int)(enemy.getW()),
                (int)(enemy.getH()),
                null
            );
        }
    }

    if(currentMove != null && !attackLanded && collisionDetection()) {
        int damage = getStrikeDamage(mainFighter, enemy, currentMove);
        enemy.takeDamage(damage);
        attackLanded = true;
        if(enemy.isDead()) {
            enemies.remove();
            enemyCurrentMove = null;
            enemy=null;
            mainFighter.setStam(Math.min(20, mainFighter.getStam() + 60));
            mainFighter.setHealth(Math.min(100, mainFighter.getHealth() + 60));
            if(enemies.isEmpty()) {
                win = true;
            }
        }
       
    }

    if( enemy != null && enemyCurrentMove != null && !enemyAttackLanded && enemyCollisionDetection()) {
        int damage = enemyCurrentMove.getDamage() + enemy.getDamage();

        mainFighter.setHealth(Math.max(0, mainFighter.getHealth() - damage));
        enemyAttackLanded = true;
    }

    g.setColor(Color.WHITE);
    g.drawString("Game Screen", 20, 20);
    backButtons.get(2).drawQs(g);

    if(loseCheck()) {
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("You Lose!", screenWidth / 2 - 50, screenHeight / 2);
    }
    
    int maxHealth = 100;
    int maxStamina = 20;

    g.setColor(Color.GRAY);
    g.fillRect(50, 130, 300, 25); // Health bar
    g.setColor(Color.GREEN);
    g.fillRect(50, 130, (int)(300 * ((double)mainFighter.getHealth() / maxHealth)), 25); // Health fill

    g.setColor(Color.WHITE);
    g.drawRect(50, 130, 300, 25); // Health border

    g.setFont(new Font("Arial", Font.PLAIN, 14));
    g.drawString("Health: " + mainFighter.getHealth(), 130, 145);

    g.setColor(Color.GRAY);
    g.fillRect(50, 160, 300, 25); // Stamina
    g.setColor(Color.BLUE);
    g.fillRect(50, 160, (int)(300 * ((double)mainFighter.getStam() / maxStamina)), 25); // Stamina fill

    g.setColor(Color.WHITE);
    g.drawRect(50, 160, 300, 25); // Stamina border
    g.setFont(new Font("Arial", Font.PLAIN, 14));
    g.drawString("Stamina: " + mainFighter.getStam(), 110, 165);

    enemy = enemies.peek();
    if(enemy != null) {
        g.setColor(Color.GRAY);
        g.fillRect(screenWidth - 350, 130, 300, 25);

        g.setColor(Color.RED);
        g.fillRect(screenWidth - 350, 130, (int)(300 * (enemy.getHealth() / maxHealth)), 25);

        g.setColor(Color.WHITE);
        g.drawRect(screenWidth - 350, 130, 300, 25);
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("Enemy Health: " + enemy.getHealth(), screenWidth - 270, 145);

        g.setColor(Color.GRAY);
        g.fillRect(screenWidth - 350, 160, 300, 25);
        g.setColor(Color.ORANGE);
        g.fillRect(screenWidth - 350, 160, (int)(300 * (enemy.getStam() / maxStamina)), 25);

        g.setColor(Color.WHITE);
        g.drawRect(screenWidth - 350, 160, 300, 25);
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("Enemy Stamina: " + enemy.getStam(), screenWidth - 270, 175);

    }
}

    private Queue<Enemies> setEs() {
        Queue<Enemies> temp = new LinkedList<Enemies>();

        temp.add(new Jon(1000, 500));
        temp.add(new Gable(1500, 500));
        return temp;
    }


    private int getStrikeDamage(
    Fighters attacker,
    Enemies defender,
    Moves move
) {

    double damage = move.getDamage();

    // fighter stat
    double staminaPercent =
    attacker.getStam() / 20.0;

    damage *= (0.5 + staminaPercent);

    return (int)Math.round(damage);

   
}
/*finish stam method nxt class */
private int getStam(
    Fighters attacker,
    Enemies defender,
    Moves move
) {

    int cost =
        move.getStamCost();

    if(attacker.getStam() <= 15) {
        cost *= 2;
    }

    if(attacker.getStam() <= 5) {
        cost *= 3;
    }

    return attacker.getStam() - cost;
}

   
private boolean collisionDetection() {
//System.out.println("calling it at least");
    
    if(currentMove == null || enemies.isEmpty()) {
        return false;
    }

    Enemies enemy = enemies.peek();

    Rectangle playerAttack = getAttackBounds(
        mainFighter.getBounds(),
        currentMove,
        mainFighter.isFacingRight()
    );

    Rectangle enemyBounds = enemy.getBounds();

    return playerAttack.intersects(enemy.getBounds());
    

}

private boolean enemyCollisionDetection() {
    if(enemyCurrentMove == null || enemies.isEmpty()) {
        return false;
    }

    Enemies enemy = enemies.peek();

    Rectangle enemyAttack = getAttackBounds(
        enemy.getBounds(),
        enemyCurrentMove,
        enemy.isFacingRight()
    );

    return enemyAttack.intersects(mainFighter.getBounds());
}


private void updateEnemyAI(Enemies enemy) {
     
    
    int playerCenter = mainFighter.getX() + mainFighter.getBounds().width / 2;

    int enemyCenter = enemy.getX() + (int)(enemy.getW() / 2);


    

    if(playerCenter > enemyCenter) {
        enemy.setFacingRight(true);
        mainFighter.setFacingRight(false);
    } else {
       enemy.setFacingRight(false);
        mainFighter.setFacingRight(true);
    }

    

    int playerRight = mainFighter.getX() + mainFighter.getBounds().width;

    int enemyRight = enemy.getX() + (int)enemy.getW();

    int edgeDistance;

    if(enemyCenter > playerCenter) {
        edgeDistance = enemy.getX() - playerRight;
    } else {
        edgeDistance = mainFighter.getX() - enemyRight;
    }

    edgeDistance = Math.max(0, edgeDistance);

    int attackRange = 0;

    for(Moves move : enemy.getMoves()) {
        attackRange = Math.max(attackRange, move.getRange() * 5);
    }

    if(enemyCurrentMove != null) {
        enemy.setDx(0);
        return;
    }

    if(edgeDistance > attackRange) {

        if(enemyCenter > playerCenter) {
            enemy.setDx(-3);
        } else {
            enemy.setDx(3);
        }
    } else {
        enemy.setDx(0);

        if(enemyCurrentMove == null) {
            enemyAttack(enemy);
        }
    }

}


private void enemyAttack(Enemies enemy) {

    long currentTime = System.currentTimeMillis();

    if(currentTime - lastEnemyAttack < 1000) {
        return;
    }

    ArrayList<Moves> availableMoves = new ArrayList<Moves>();


    for(Moves move : enemy.getMoves()) {
        if(enemy.getStam() >= move.getStamCost()) {
            availableMoves.add(move);
        }
    }

    if(availableMoves.isEmpty()) {
        return;
    }

    int randomMove = (int)(Math.random() * availableMoves.size());

    Moves selectedMove = availableMoves.get(randomMove);

    enemyCurrentMove = selectedMove;

    enemy.setStam(enemy.getStam() - selectedMove.getStamCost());

    lastEnemyAttack = currentTime;

    enemyAttackLanded = false;

    Timer timer = new Timer(300, e -> {
        enemyCurrentMove = null;
        enemyAttackLanded = false;
    });

    timer.setRepeats(false);
    timer.start();
    
}

private Boolean loseCheck() {
    if(mainFighter.getHealth() <= 0) {
        return true;
    }
    return false;}


    private void regenerateStamina() {

    long currentTime =
        System.currentTimeMillis();

        if(currentMove != null) {
    return;
    }

    if(currentTime - lastStaminaRegen < 1000) {
    return;
    }

    lastStaminaRegen = currentTime;

    if(mainFighter.getStam() < 20) {

        mainFighter.setStam(
            mainFighter.getStam() + 1
        );
    }

    Enemies enemy = enemies.peek();

    if(enemy != null &&
       enemy.getStam() < 20) {

        enemy.setStam(
            enemy.getStam() + 1
        );
    }
}

private Rectangle getAttackBounds( Rectangle attacker, Moves move, boolean isFacingRight) {
   
    int attackRange = move.getRange() * 50;

    int overlap = 50;

    if(isFacingRight) {
        return new Rectangle(
            attacker.x + attacker.width - overlap,
            attacker.y,
            attacker.width + attackRange + overlap,
            attacker.height
        );
    } else {
        return new Rectangle(
            attacker.x - attackRange + overlap,
            attacker.y,
            attacker.width + attackRange + overlap,
            attacker.height
        );
    }

}

	 /* old collision method: private void checkMoveCollision() {

    if(currentMove == null) {
        return;
    }

    if(enemies.isEmpty()) {
        return;
    }

    Enemies enemy = enemies.peek();

    int fighterFront =
        mainFighter.getX() + (int)mainFighter.getW();

    int enemyFront =
        enemy.getX();

    int distance =
        enemyFront - fighterFront;

    if(distance <= currentMove.getRange() * 50) {

        int finalDamage =
            getStrikeDamage(
                mainFighter,
                enemy,
                currentMove
            );

        enemy.takeDamage(finalDamage);

        System.out.println(
            "Hit for " + finalDamage +
            " damage! Enemy HP: " +
            enemy.getHealth()
        );

        if(enemy.isDead()) {

            enemies.remove();

            if(enemies.isEmpty()) {
                System.out.println("All enemies defeated!");
            }
        }

        currentMove = null;
    }
}*/

    private void startPlayerAttack(int moveIndex) {
       if(moveIndex >= mainFighter.getMoves().size()) {
        return;
    }
        Moves selectedMove = mainFighter.getMoves().get(moveIndex);

        if (mainFighter.getStam() < selectedMove.getStamCost()) {
            return;
        }

        mainFighter.setStam(mainFighter.getStam() - selectedMove.getStamCost());
        currentMove = selectedMove;
        attackLanded = false;

        Timer timer = new Timer(300, e -> {
            currentMove = null;
            attackLanded = false;
        });
        
        timer.setRepeats(false);
        timer.start();


}

    private Enemies createEnemy(String string) {
       if(string.equals("Jon")) {
        return new Jon(1000, 500);
    }
        if(string.equals("Gable")) {
        return new Gable(1500, 500);}

        return null;
}


}