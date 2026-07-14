import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

public class App {
    static int updatePeriod = 15;
    static int screenWidth = 800;
    static int screenHeight = 600;
    static boolean doLoop = true;
    static newKeylistener k = new newKeylistener();
    static newMouseListener m = new newMouseListener();
    static JFrame j = new JFrame();
    static JPanel p = new JPanel();
    static Draw draw = new Draw();
    static PhysicsWorld physicsWorld = new PhysicsWorld();
    static ArrayList<Spring> springs = new ArrayList<>();
    static Point lastWindowPoint = new Point(0, 0);
    static long lastFPSCheck = System.nanoTime();
    static long currentFPSCheck = System.nanoTime();
    static boolean showKeybindMenu = true;

    public static void main(String[] args) throws Exception {
        screenWidth = (int) physicsWorld.bounds.w;
        screenHeight = (int) physicsWorld.bounds.h;
        j = initFrame(j);
        j.add(p);
        j.add(draw);

        // Vertex v1 = new Vertex(200, 100, 0, 0, 0, 0, 10, true);
        // Vertex v2 = new Vertex(300, 100, 0, 0, 0, 0, 10, false);
        // Vertex v3 = new Vertex(400, 100, 0, 0, 0, 0, 10, false);
        // Spring s1 = new Spring(v1, v2, 10);
        // Spring s2 = new Spring(v2, v3, 10);

        //createNet(100, 100, 300, 150, 10, 1,5, 10);
        
        // createSquare(100, 100, 100, 100, 10, 20);
        // createSquare(220, 100, 100, 100, 10, 20);
        // createSquare(340, 100, 100, 100, 10, 20);
        // createSquare(460, 100, 100, 100, 10, 20);
        // createSquare(580, 100, 100, 100, 10, 20);
        // createSquare(700, 100, 100, 100, 10, 20);
        
        //Vertex v1 = new Vertex(200, 100, 100, false);
        //Vertex v2 = new Vertex(500, 100, 50, false);

        draw.repaint();
        System.setProperty("sun.java2d.opengl", "true");
        if(doLoop){
            Timer time = new Timer();
            TimerTask task = new TimerTask(){
                @Override
                public void run(){
                    update(draw);
                }
            };
            time.scheduleAtFixedRate(task, 0, updatePeriod);
        }
    }
    static public void update(Draw draw){
        draw.background(100, 100, 100);

        // handle delta time
        currentFPSCheck = System.nanoTime();
        long frameTimeNanos = currentFPSCheck - lastFPSCheck;
        float deltaSeconds = Math.max(0.7f, Math.min(frameTimeNanos / 1_000_000_000.0f, 0.1f));

        draw.fill(255, 255, 255);
        if(k.keyJustPressed(82)) {
            showKeybindMenu = !showKeybindMenu;
        }
        if(showKeybindMenu) drawKeybindMenu(draw);
        
        draw.text("FPS: " + (int) (1_000_000_000 / frameTimeNanos), 20, 20);

        // update physics
        physicsWorld.update(draw, m, k, deltaSeconds);
        
        lastFPSCheck = currentFPSCheck;
        draw.repaint();
    }

    static public void drawKeybindMenu(Draw draw){
        draw.fill(50, 50, 50);
        draw.rect(0, 0, 300, screenHeight);
        draw.fill(255, 255, 255);
        draw.text("R: Show/Hide Keybinds", 20, 50);
        draw.text("L Shift: Draw Verticies", 20, 80);
        draw.text("CTRL: Draw Springs", 20, 110);
        draw.text("ALT: Delete Verticies", 20, 140);
        draw.text("Space: Drag Verticies", 20, 170);
        draw.text("F: Lock / Unlock Vertecies", 20, 200);
    }

    static public JFrame initFrame(JFrame j){
        j.setSize(screenWidth, screenHeight);
		j.setBackground(Color.gray);
        j.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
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
    public int[] getScreenSize(){
        int[] vals = new int[2];
        vals[0] = screenWidth;
        vals[1] = screenHeight;
        return vals;
    }
    public static void createNet(int x, int y, int w, int h, int xSegments, int ySegments, float springForce, float pointMass){
        if (xSegments <= 0 || ySegments <= 0) return;

        // number of vertices across/down
        int cols = xSegments;
        int rows = ySegments;

        float stepX = (float) w / (float) xSegments;
        float stepY = (float) h / (float) ySegments;

        Vertex[][] grid = new Vertex[cols][rows];


        // create vertices
        for (int i = 0; i < cols; i++){
            for (int j = 0; j < rows; j++){
                float vx = x + i * stepX;
                float vy = y + j * stepY;
                boolean locked = false;
                // lock the four corner vertices
                if ((i == 0 || i == cols - 1) && (j == 0)) locked = true;
                Vertex v = new Vertex(vx, vy, pointMass, locked);
                grid[i][j] = v;
            }
        }

        // create springs between horizontal and vertical neighbors
        for (int i = 0; i < cols; i++){
            for (int j = 0; j < rows; j++){
                Vertex current = grid[i][j];
                if (i + 1 < cols){
                    Spring s = new Spring(current, grid[i+1][j], springForce);
                    springs.add(s);
                }
                if (j + 1 < rows){
                    Spring s = new Spring(current, grid[i][j+1], springForce);
                    springs.add(s);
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
