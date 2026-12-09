import java.awt.*;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import javax.swing.*;

public class Main extends JFrame{

	
	public Main () {
		super("RPG Game");
		setSize(Toolkit.getDefaultToolkit().getScreenSize().width, Toolkit.getDefaultToolkit().getScreenSize().height);

		Game play = new Game();
		((Component) play).setFocusable(true);
		
		Color RoyalBlue = new Color(7,0,51);
		
		
		setBackground(RoyalBlue);
		
		
		getContentPane().add(play);
		
		
		addWindowListener(new WindowListener() {

			@Override
			public void windowActivated(WindowEvent e) {
				// TODO Auto-generated method stub
				//throw new UnsupportedOperationException("Unimplemented method 'windowActivated'");
			}

			@Override
			public void windowClosed(WindowEvent e) {
				// TODO Auto-generated method stub
				//throw new UnsupportedOperationException("Unimplemented method 'windowClosed'");
			}

			@Override
			public void windowClosing(WindowEvent e) {
				// TODO Auto-generated method stub
				//throw new UnsupportedOperationException("Unimplemented method 'windowClosing'");
				play.writeToFile();
			}

			@Override
			public void windowDeactivated(WindowEvent e) {
				// TODO Auto-generated method stub
				//throw new UnsupportedOperationException("Unimplemented method 'windowDeactivated'");
			}

			@Override
			public void windowDeiconified(WindowEvent e) {
				// TODO Auto-generated method stub
				//throw new UnsupportedOperationException("Unimplemented method 'windowDeiconified'");
			}

			@Override
			public void windowIconified(WindowEvent e) {
				// TODO Auto-generated method stub
				//throw new UnsupportedOperationException("Unimplemented method 'windowIconified'");
			}

			@Override
			public void windowOpened(WindowEvent e) {
				// TODO Auto-generated method stub
				//throw new UnsupportedOperationException("Unimplemented method 'windowOpened'");
				play.createSaveFile();
				play.readFile();
			}
		 });
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setVisible(true);
		
	}
	

	public static void main(String[] args) {
		Main run = new Main();
		

	}


}