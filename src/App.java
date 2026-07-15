import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

public class App {
    // boiler plate vars
    static int updatePeriod = 15;
    static int screenWidth;
    static int screenHeight;

    // input listeners
    static newKeylistener k = new newKeylistener();
    static newMouseListener m = new newMouseListener();
    
    // window and draw definitions
    static JFrame j = new JFrame();
    static JPanel p = new JPanel();
    static Draw draw = new Draw();

    static PhysicsWorld physicsWorld = new PhysicsWorld();
    static Point lastWindowPoint = new Point(0, 0); // used for calculating the movement of the window

    // Timing 
    static long lastFPSCheck = System.nanoTime();
    static long currentFPSCheck = System.nanoTime();

    static boolean showKeybindMenu = true;

    public static void main(String[] args) throws Exception {
        // ensure screen size matches the values loaded from world_settings.json
        screenWidth = (int) physicsWorld.bounds.w;
        screenHeight = (int) physicsWorld.bounds.h;

        // init jframe
        j = initFrame(j);
        j.add(p);
        j.add(draw);

        // ensure there is a frame even if the sim breaks in update()
        draw.repaint();
        System.setProperty("sun.java2d.opengl", "true");

        // initialize UI
        UI.init(screenWidth, screenHeight, draw, k, physicsWorld);

        Timer time = new Timer();
        TimerTask task = new TimerTask(){
            @Override
            public void run(){
                update(draw);
            }
        };
        time.scheduleAtFixedRate(task, 0, updatePeriod);
    }

    static public void update(Draw draw){
        draw.background(100, 100, 100);

        // handle delta time
        currentFPSCheck = System.nanoTime();
        long frameTimeNanos = currentFPSCheck - lastFPSCheck;
        float deltaSeconds = Math.max(0.7f, Math.min(frameTimeNanos / 1_000_000_000.0f, 0.1f));

        // update physics
        physicsWorld.update(draw, m, k, deltaSeconds);

        // Draw UI
        UI.update(frameTimeNanos);
        
        lastFPSCheck = currentFPSCheck;

        draw.repaint();
    }

    static public JFrame initFrame(JFrame j){
        j.setSize(screenWidth, screenHeight);
		j.setBackground(Color.gray);
        j.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        // add listeners
        k.addSelf(j);
        m.addSelf(j);

        // set icon image
        try {
            File imageFile = new File("Icon.png");
            BufferedImage image = ImageIO.read(imageFile);
            j.setIconImage(image);
        } catch (IOException e) {
        }   

        j.setVisible(true);

        // listen for when the window is moved
        j.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent e) {
                Point p = j.getLocation();
                float xMoved = lastWindowPoint.x - p.x;
                float yMoved = lastWindowPoint.y - p.y;
                for(Vertex v : Vertex.vertecies){
                    if(!v.getIsLocked()) v.addPosition(xMoved, yMoved);
                }
                lastWindowPoint = p;
            }
        });

        return j;
    }
    
    public static void createNet(int x, int y, int w, int h, int xSegments, int ySegments, float springForce, float pointMass){
        if (xSegments <= 0 || ySegments <= 0) return;

        // number of vertices across/down

        float stepX = (float) w / (float) xSegments;
        float stepY = (float) h / (float) ySegments;

        Vertex[][] grid = new Vertex[xSegments][ySegments];

        // create vertices
        for (int i = 0; i < xSegments; i++){
            for (int j = 0; j < ySegments; j++){
                float vx = x + i * stepX;
                float vy = y + j * stepY;
                // lock the top left and right corners
                boolean locked = ((i == 0 || i == xSegments - 1) && (j == 0));
                Vertex v = new Vertex(vx, vy, pointMass, locked);
                grid[i][j] = v;
            }
        }

        // create springs between horizontal and vertical neighbors
        for (int i = 0; i < xSegments; i++){
            for (int j = 0; j < ySegments; j++){
                Vertex current = grid[i][j];
                if (i + 1 < xSegments){
                    Spring s = new Spring(current, grid[i+1][j], springForce);
                    Spring.springs.add(s);
                }
                if (j + 1 < ySegments){
                    Spring s = new Spring(current, grid[i][j+1], springForce);
                    Spring.springs.add(s);
                }
            }
        }
    }
    
    public static void createSquare(int x, int y, int w, int h, float springForce, float pointMass){
        Vertex v1 = new Vertex(x, y, pointMass, false);
        Vertex v2 = new Vertex(x+w, y, pointMass, false);
        Vertex v3 = new Vertex(x+w, y+h, pointMass, false);
        Vertex v4 = new Vertex(x, y+h, pointMass, false);
        
        Spring s1 = new Spring(v1, v2, springForce);
        Spring s2 = new Spring(v2, v3, springForce);
        Spring s3 = new Spring(v3, v4, springForce);
        Spring s4 = new Spring(v4, v1, springForce);
        Spring s5 = new Spring(v1, v3, springForce);
        Spring s6 = new Spring(v2, v4, springForce);
    }
}
