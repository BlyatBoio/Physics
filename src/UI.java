public class UI {
    private static int screenWidth;
    private static int screenHeight;
    private static Draw draw;
    private static boolean showKeybindMenu = true;
    private static newKeylistener k;
    private static PhysicsWorld world;

    public static void init(int screenWidth, int screenHeight, Draw draw, newKeylistener k, PhysicsWorld world){
        UI.screenWidth = screenWidth;
        UI.screenHeight = screenHeight;
        UI.draw = draw;
        UI.k = k;
        UI.world = world;
    }

    public static void update(long frameTimeNanos){
        draw.fill(255, 255, 255);

        if(k.keyJustPressed(82)) showKeybindMenu = !showKeybindMenu; // toggle keybind menu

        if(showKeybindMenu) drawKeybindMenu();
        draw.text("FPS: " + (int) (1_000_000_000 / frameTimeNanos), 20, 20);

        // draw mode
        switch(world.drawMode){
            case VERTEX -> draw.text("Current Draw Mode: Vertex", 80, 20);
            case SPRING -> draw.text("Current Draw Mode: Spring", 80, 20);
            case DELETE -> draw.text("Current Draw Mode: Delete", 80, 20);
            case DRAG -> draw.text("Current Draw Mode: Drag", 80, 20);
            case MOTOR -> draw.text("Current Draw Mode: Motor", 80, 20);
        }

    }
    public static void drawKeybindMenu(){
        draw.fill(50, 50, 50);
        draw.rect(0, 0, 300, screenHeight);
        draw.fill(255, 255, 255);

        draw.text("R: Show/Hide Keybinds", 20, 50);
        draw.text("L Shift: Draw Verticies", 20, 80);
        draw.text("CTRL: Draw Springs", 20, 110);
        draw.text("ALT: Delete Verticies", 20, 140);
        draw.text("Space: Drag Verticies", 20, 170);
        draw.text("M: Create a motor", 20, 200);
        draw.text("F: Lock / Unlock Vertecies", 20, 230);
    }

}
