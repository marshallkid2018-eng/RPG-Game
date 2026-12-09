
import javax.swing.ImageIcon;

public class Jon extends Enemies {
    public Jon(int x, int y) {
        super(x, y, 300, 300, 20, 
    70, 20, 20,0, false, new ImageIcon("jon.png"), 
        new Punches(10, 5, 300, 300, 5, 5, 7, 7,new ImageIcon("JonPunchRight.png"), new ImageIcon("JonPunchLeft.png")),
        
        new Kicks(10, 5, 300, 300, 6, 8, 4, 10,  new ImageIcon("JonKickRight.png"), new ImageIcon("JonKickLeft.png")));
        
         
    }

    public String toString() {
        return "Jon";
    }
    
}
