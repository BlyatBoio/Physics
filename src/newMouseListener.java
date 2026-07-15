
import java.awt.Component;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.Timer;
import java.util.TimerTask;


public class newMouseListener implements MouseMotionListener, MouseListener{
    public float movedX = 0;
    public float movedY = 0;
    float prevXPos = 0;
    float prevYPos = 0;
    int timeSinceMoved = 0;
    public int mouseX = 0;
    public int mouseY = 0;
    public boolean didToggleLocked = false;
    public boolean mouseIsDown = false;
    public Point mousePressedPoint;

    public newMouseListener(){
        Timer time = new Timer();
        TimerTask task = new TimerTask(){
            @Override
            public void run(){
                mouseNotMoved();
            }
        };
        time.scheduleAtFixedRate(task, 0, 16);
    }
    private void mouseNotMoved(){
        if(timeSinceMoved == 0){
            movedX = 0;
            movedY = 0;
        }
        timeSinceMoved ++;
    }
    
    public void addSelf(Component component){
        component.addMouseMotionListener(this);
        component.addMouseListener(this);
    }
 
    @Override
    public void mouseDragged(MouseEvent e) {
        timeSinceMoved = 0;
        movedX = e.getXOnScreen() - prevXPos;
        movedY = e.getYOnScreen() - prevYPos;
        prevXPos = e.getXOnScreen();
        prevYPos = e.getYOnScreen();

        Point origin = App.j.getLocationOnScreen();
        mouseX = e.getXOnScreen() - origin.x - 5;
        mouseY = e.getYOnScreen() - origin.y - 25;
    }
    @Override
    public void mouseMoved(MouseEvent e) {
        timeSinceMoved = 0;
        movedX = e.getXOnScreen() - prevXPos;
        movedY = e.getYOnScreen() - prevYPos;
        prevXPos = e.getXOnScreen();
        prevYPos = e.getYOnScreen();

        Point origin = App.j.getLocationOnScreen();
        mouseX = e.getXOnScreen() - origin.x - 5;
        mouseY = e.getYOnScreen() - origin.y - 25;
    }
    @Override
    public void mouseClicked(MouseEvent e) {
    }
    @Override
    public void mousePressed(MouseEvent e) {
        mouseIsDown = true;
        Point origin = App.j.getLocationOnScreen();
        mouseX = e.getXOnScreen() - origin.x - 5;
        mouseY = e.getYOnScreen() - origin.y - 25;

        mousePressedPoint = new Point(mouseX, mouseY);
    }
    @Override
    public void mouseReleased(MouseEvent e) {
        mouseIsDown = false;
    }
    @Override
    public void mouseEntered(MouseEvent e) {
        mouseIsDown = false;
    }
    @Override
    public void mouseExited(MouseEvent e) {
        mouseIsDown = false;
    }
}
