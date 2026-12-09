
import javax.swing.ImageIcon;

public class Ilia extends Fighters {
    
   
    

    public Ilia(int x, int y) {
        super(x, y, 300, 300, 25, 
        110, 28, 28,0, true, new ImageIcon("ilia.png"), 
        new Punches(10, 5, 300, 300, 17, 5, 7, 3,  new ImageIcon("IliaPunchRight.png"), new ImageIcon("IliaPunchLeft.png")),
        
        new Kicks(10, 5, 300, 300, 10, 8, 4, 7,  new ImageIcon("IliaKickRight.png"), new ImageIcon("IliaKickLeft.png")));
        
         
    }

    public String toString() {
        return "Ilia";
    }
    
}
