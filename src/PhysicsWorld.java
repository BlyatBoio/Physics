import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

public class PhysicsWorld {
    // world settings
    private boolean doGravity = true;
    private float gravityStrength = 1;
    private boolean doAirReistance = false;
    private float airDensity = 1;
    public Bounds bounds = new Bounds();
    private EdgeBehaviour edgeBehaviour = EdgeBehaviour.Loop;

    // collision grid settings
    public int gridSegmentsX = 5;
    public int gridSegmentsY = 5;
    public static float cellW;
    public static float cellH;

    // file loading
    private final Path settingsFilePath = Paths.get("world_settings.json");
    
    // interactivity and drawing
    private boolean mouseWasDown = false;
    private boolean newVertexFixed = true;
    private boolean hasSelectedV1 = false;
    private Vertex v1 = null;
    private Vertex v2 = null;
    private Vertex copyVertex = null;
    public DrawMode drawMode = DrawMode.DRAG;
    private Vertex draggedVertex = null;

    private enum EdgeBehaviour {
        Wall,
        Loop, // passes from left side to right, bottom to top, etc.
        None
    }

    public enum DrawMode {
        VERTEX,
        SPRING,
        DELETE,
        DRAG,
        MOTOR 
    }

    public PhysicsWorld () {
        this.readJsonSettings(); // load settings from world_settings.json

        // initialize collision grid
        for(int x = 0; x < this.gridSegmentsX; x++){
            ArrayList<ArrayList<Vertex>> newXArray = new ArrayList<>();
            for(int y = 0; y < this.gridSegmentsY; y++){
                newXArray.add(new ArrayList<>());
            }
            Vertex.colisionGrid.add(newXArray);
        }
        
        PhysicsWorld.cellW = this.bounds.w / Math.max(this.gridSegmentsX, 1);
        PhysicsWorld.cellH = this.bounds.h / Math.max(this.gridSegmentsY, 1);
    }
 
    public void update(Draw draw, newMouseListener m, newKeylistener k, float deltaTime){
        draw.fill(0, 0, 0);

        // arrays to avoid deletion while itterating over the main array
        ArrayList<Spring> springsToRemove = new ArrayList<>();
        ArrayList<Motor> motorsToRemove = new ArrayList<>();
        ArrayList<Vertex> verticesToRemove = new ArrayList<>();

        // update springs
        for (Spring s : Spring.springs) {
            if (s.isOrphaned()) {
                springsToRemove.add(s);
                continue;
            }
            s.update();
        }
        Spring.springs.removeAll(springsToRemove);

        // update motors
        for (Motor motor : Motor.motors) {
            if (motor.isOrphaned()) {
                motorsToRemove.add(motor);
                continue;
            }
            motor.removeOrphanedConnectedVertices();
            motor.update();
        }
        Motor.motors.removeAll(motorsToRemove);

        // apply forces and integrate vertices
        for (Vertex v : Vertex.vertecies) {
            if (this.doGravity) v.addForce(new Force(0, v.getMass() * this.gravityStrength));

            if (this.doAirReistance && v.getVelocity() != null) {
                Vec velocity = v.getVelocity();
                float speed = velocity.mag();

                if (speed > 0.0001f) {
                    Vec dragDirection = v.getVelocity().getCopy().scalarMult(-1).normalize();
                    float dragCoefficient = 0.47f;
                    float referenceArea = 0.1f;
                    float dragAcceleration = 0.5f * this.airDensity * dragCoefficient * referenceArea * speed * speed / Math.max(v.getMass(), 1.0f);

                    v.addForce(new Force(dragDirection.scalarMult(dragAcceleration)));
                }
            }

            v.update(deltaTime);
        }

        // update collision grid and handle spring collisions
        for (Vertex v : Vertex.vertecies) {
            int newColX = 0;
            int newColY = 0;
            if (cellW > 0) newColX = (int) Math.floor(v.getX() / cellW);
            if (cellH > 0) newColY = (int) Math.floor(v.getY() / cellH);
            newColX = Math.max(0, Math.min(newColX, this.gridSegmentsX - 1));
            newColY = Math.max(0, Math.min(newColY, this.gridSegmentsY - 1));

            if (newColX != v.colGridX || newColY != v.colGridY){
                ArrayList<Vertex> oldColGrid = Vertex.colisionGrid.get(v.colGridX).get(v.colGridY);
                if(oldColGrid.contains(v)) oldColGrid.remove(oldColGrid.indexOf(v));
                Vertex.colisionGrid.get(newColX).get(newColY).add(v);
                v.colGridX = newColX;
                v.colGridY = newColY;
            }
            for (Spring s : Spring.springs) {
                if(s.v1 != v && s.v2 != v) handleCollision(v, s);
            }
        }

        // run collisions cell-by-cell using neighboring cells
        for (int x = 0; x < this.gridSegmentsX; x++){
            for (int y = 0; y < this.gridSegmentsY; y++){
                ArrayList<Vertex> cellVerts = Vertex.colisionGrid.get(x).get(y);

                // collisions within the same cell
                for (int i = 0; i < cellVerts.size(); i++){
                    for (int j = i + 1; j < cellVerts.size(); j++){
                        handleCollision(cellVerts.get(i), cellVerts.get(j));
                    }
                }

                // collisions with selected neighboring cells
                ArrayList<Vertex> neighbors = new ArrayList<>();
                int[] offsetX = {0, 1, 1, 1};
                int[] offsetY = {1, -1, 0, 1};

                for (int idx = 0; idx < offsetX.length; idx++){
                    int nx = x + offsetX[idx];
                    int ny = y + offsetY[idx];
                    if (nx < 0 || nx >= this.gridSegmentsX || ny < 0 || ny >= this.gridSegmentsY) continue;
                    neighbors.addAll(Vertex.colisionGrid.get(nx).get(ny));
                }

                for (Vertex a : cellVerts){
                    for (Vertex b : neighbors){
                        handleCollision(a, b);
                    }
                }
            }
        }

        handleInteraction(draw, m, k, verticesToRemove);

        // edge behaviour
        switch (this.edgeBehaviour) {
            case Loop -> {
                for (Vertex v : Vertex.vertecies) {
                    if(v.getX() > this.bounds.w) v.setX(0);
                    else if(v.getY() > this.bounds.h) v.setY(0);
                    else if(v.getX() < 0) v.setX(this.bounds.w);
                    else if(v.getY() < 0) v.setY(this.bounds.h);
                    draw.circle((int) (v.getX() - v.getMass()/2), (int) (v.getY() - v.getMass()/2), (int) v.getMass());
                }
            }
            case Wall -> {
                for (Vertex v : Vertex.vertecies) {
                    float radius = v.getMass() / 2f;
                    if (v.getX() + radius >= this.bounds.w - 15) {
                        v.setX(this.bounds.w - radius - 20);
                        v.setVelocityX(0);
                        v.setAccelerationX(0);
                    }
                    else if (v.getY() + radius >= this.bounds.h - 40) {
                        v.setY(this.bounds.h - radius - 40);
                        v.setVelocityY(0);
                        v.setAccelerationY(0);
                    }
                    else if (v.getX() - radius <= 0) {
                        v.setX(radius);
                        v.setVelocityX(0);
                        v.setAccelerationX(0);
                    }
                    else if (v.getY() - radius <= 0) {
                        v.setY(radius);
                        v.setVelocityY(0);
                        v.setAccelerationY(0);
                    }
                    draw.circle((int) (v.getX() - v.getMass()/2), (int) (v.getY() - v.getMass()/2), (int) v.getMass());
                }
            }
            case None -> {}
            default -> throw new AssertionError("Physics World edge behaviour does not exist");
        }
        Vertex.vertecies.removeAll(verticesToRemove);

        // draw springs
        for (Spring s : Spring.springs){
            draw.line((int) s.v1.getX(), (int) s.v1.getY(), (int) s.v2.getX(), (int) s.v2.getY());
        }

        // draw torque above motors
        for (Motor motor : Motor.motors) {
            if (motor == null || motor.getVertex() == null) continue;
            draw.text("Torque: " + (int) motor.getTorque() + " N", (int) motor.getVertex().getX(), (int) motor.getVertex().getY() - 20);
        }
    }

    private void handleInteraction(Draw draw, newMouseListener m, newKeylistener k, ArrayList<Vertex> verticesToRemove){
        // handle draw mode keybinds
        if(k.keyJustPressed(18)) {
            drawMode = DrawMode.DELETE;
        }
        else if(k.keyJustPressed(16)){
            drawMode = DrawMode.VERTEX;
        }
        else if(k.keyJustPressed(17)){
            drawMode = DrawMode.SPRING;
        }
        else if(k.keyJustPressed(32)){
            drawMode = DrawMode.DRAG;
        }
        else if(k.keyJustPressed(77)){
            drawMode = DrawMode.MOTOR;
        }
        // paste vertex
        else if(k.keyIsDown(17)&&k.keyJustPressed(86) && copyVertex != null) {
            new Vertex(
                m.mouseX, 
                m.mouseY, 
                copyVertex.getVelocity().getCopy(), 
                copyVertex.getAcceleration().getCopy(), 
                copyVertex.getMass(), 
                true);
        }
        // unlock all vertecies
        else if(k.keyIsDown(17)&&k.keyJustPressed(70)) {
            for (Vertex v : Vertex.vertecies){
                v.unlock();
            }
        }
        // on mouse release
        if(m.mouseIsDown == false && mouseWasDown == true) {
            mouseWasDown = false;
            // create new vertex
            switch(drawMode){
                case DrawMode.VERTEX -> {
                    new Vertex(
                        m.mousePressedPoint.x, 
                        m.mousePressedPoint.y, 
                        (float) Math.sqrt(
                            (m.mousePressedPoint.x-m.mouseX)*(m.mousePressedPoint.x-m.mouseX) + 
                            (m.mousePressedPoint.y-m.mouseY)*(m.mousePressedPoint.y-m.mouseY)), 
                        newVertexFixed);
                    newVertexFixed = true;
                }
                case DrawMode.MOTOR -> {

                    float torque = (float) Math.sqrt(
                        (m.mousePressedPoint.x-m.mouseX)*(m.mousePressedPoint.x-m.mouseX) + 
                        (m.mousePressedPoint.y-m.mouseY)*(m.mousePressedPoint.y-m.mouseY));

                    Vertex motorVertex = new Vertex(m.mousePressedPoint.x, m.mousePressedPoint.y, 20, true);
                    new Motor(motorVertex, torque);
                }
                case DrawMode.SPRING -> {
                    for(Vertex v : Vertex.vertecies){
                        float dx = v.getX() - m.mouseX;
                        float dy = v.getY() - m.mouseY;
                        float dist = (float) Math.sqrt(dx * dx + dy * dy);
                        if(dist <= (10 + Math.sqrt((m.movedX*m.movedX) + (m.movedY*m.movedY))) + v.getMass()/2) {
                            v2 = v;
                            break;
                        }
                    }
                    if(v1 != null) {
                        if(v2 == null){
                            v2 = new Vertex(
                                m.mouseX, 
                                m.mouseY, 
                                (copyVertex==null)?10:copyVertex.getMass(), 
                                true);
                        }
                        new Spring(v1, v2, 10);

                        for (Motor motor : Motor.motors) {
                            if (motor.getVertex() == v1 || motor.getVertex() == v2) {
                                Vertex connectedVertex = motor.getVertex() == v1 ? v2 : v1;
                                motor.addConnectedVertex(connectedVertex);
                            }
                        }
                    }
                    v1 = null;
                    v2 = null;
                    hasSelectedV1 = false;
                    
                }
                default -> {}
            }
        }

        // hover vertex interactions
        for(Vertex v : Vertex.vertecies){
            float dx = v.getX() - m.mouseX;
            float dy = v.getY() - m.mouseY;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);

            // if the current vertex is hovered by the mouse
            if(dist <= (10 + Math.sqrt((m.movedX*m.movedX) + (m.movedY*m.movedY))) + v.getMass()/2) {
                // copy vertex
                if(k.keyIsDown(17)&&k.keyIsDown(67)) copyVertex = v;
                else if (k.keyJustPressed(70)) {
                    v.toggleLock();
                    m.didToggleLocked = false;
                }
                else if(m.mouseIsDown){
                    switch (drawMode) {
                        case DELETE -> verticesToRemove.add(v);
                        // set start vertex for spring
                        case SPRING -> {
                            mouseWasDown = true;
                            if(!hasSelectedV1){
                                hasSelectedV1 = true;
                                v1 = v;
                            }
                        }
                        // drag vertex
                        case DRAG -> {
                            if (draggedVertex == null) draggedVertex = v;
                            break;
                        }
                        default -> {
                        }
                    }
                }
            }
        }

        // handle vertex dragging
        if(m.mouseIsDown == false) draggedVertex = null;

        if (draggedVertex != null) {
            draggedVertex.setX(m.mouseX);
            draggedVertex.setY(m.mouseY);
            draggedVertex.setVelocity(new Vec(0, 0));
            draggedVertex.setAcceleration(new Vec(0, 0));
            draggedVertex.setTotalForceApplied(new Vec(0, 0));
        }
        
        // draw line for springs
        if(m.mouseIsDown && drawMode == DrawMode.SPRING && hasSelectedV1) {
            draw.line((int) v1.getX(), (int) v1.getY(), (int) m.mouseX, (int) m.mouseY);
        }
    
        // draw for new vertex
        if(drawMode == DrawMode.VERTEX && m.mouseIsDown){
            mouseWasDown = true;
            float mass = (float) Math.sqrt(
                (m.mousePressedPoint.x-m.mouseX)*(m.mousePressedPoint.x-m.mouseX) + 
                (m.mousePressedPoint.y-m.mouseY)*(m.mousePressedPoint.y-m.mouseY));
            draw.circle(m.mousePressedPoint.x - (int) mass/2, m.mousePressedPoint.y - (int) mass/2, (int) mass);
            if(k.keyJustPressed(70)) newVertexFixed = !newVertexFixed;
        }

        // draw for new motor
        if(drawMode == DrawMode.MOTOR && m.mouseIsDown){
            mouseWasDown = true;
            float torque = (float) Math.sqrt(
                (m.mousePressedPoint.x-m.mouseX)*(m.mousePressedPoint.x-m.mouseX) + 
                (m.mousePressedPoint.y-m.mouseY)*(m.mousePressedPoint.y-m.mouseY));
            draw.circle(m.mousePressedPoint.x - 10, m.mousePressedPoint.y - 10, 20);
            draw.text("Torque: " + (int) torque + " N", (int) m.mousePressedPoint.x, (int) m.mousePressedPoint.y - 20);
        }

    }

    private void handleCollision(Vertex a, Vertex b) {
        if (a == b || !a.getDoesCollisions() || !b.getDoesCollisions()) return;

        // are they coliding
        float dx = a.getX() - b.getX();
        float dy = a.getY() - b.getY();
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        float minDist = (a.getMass() + b.getMass()) / 2f;

        if (dist <= 0.0001f || dist >= minDist) return;
        
        Vec normal = new Vec(dx / dist, dy / dist);
        float overlap = minDist - dist;

        float invMassA = a.getIsLocked() ? 0f : 1f / Math.max(a.getMass(), 0.0001f);
        float invMassB = b.getIsLocked() ? 0f : 1f / Math.max(b.getMass(), 0.0001f);
        float totalInvMass = invMassA + invMassB;
        if (totalInvMass <= 0f) return;

        float correction = overlap / totalInvMass * 0.5f;

        if (!a.getIsLocked()) a.addPosition(normal.getCopy().scalarMult(correction * invMassA));
        if (!b.getIsLocked()) b.addPosition(normal.getCopy().scalarMult(-correction * invMassB));

        Vec relVel = a.getVelocity().getCopy().sub(b.getVelocity());
        float sepVel = relVel.dot(normal);
        if (sepVel > 0f) return;

        float restitution = 1f;
        float impulseMag = -(1f + restitution) * sepVel / totalInvMass;

        Vec impulse = normal.getCopy().scalarMult(impulseMag);
        if (!a.getIsLocked()) a.addVelocity(impulse.getCopy().scalarMult(invMassA));
        if (!b.getIsLocked()) b.addVelocity(impulse.getCopy().scalarMult(-invMassB));
    }

    private void handleCollision(Vertex vertex, Spring spring) {
        if ((vertex == null || spring == null) || (!vertex.getDoesCollisions() || !spring.getDoesCollisions())) return;

        Vertex a = spring.v1;
        Vertex b = spring.v2;
        float segX = b.getX() - a.getX();
        float segY = b.getY() - a.getY();
        float segLenSq = segX * segX + segY * segY;
        if (segLenSq <= 0.0001f) return;

        float previousX = vertex.getPreviousX();
        float previousY = vertex.getPreviousY();
        boolean sweptAcrossSpring = CollisionHelper.lineLine(previousX, previousY, vertex.getX(), vertex.getY(), a.getX(), a.getY(), b.getX(), b.getY());

        float px = vertex.getX() - a.getX();
        float py = vertex.getY() - a.getY();
        float t = (px * segX + py * segY) / segLenSq;
        t = Math.max(0f, Math.min(1f, t));

        float closestX = a.getX() + segX * t;
        float closestY = a.getY() + segY * t;

        float dx = vertex.getX() - closestX;
        float dy = vertex.getY() - closestY;
        float distSq = dx * dx + dy * dy;
        float radius = vertex.getMass() / 2f;
        if (distSq <= 0.000001f) {
            Vec edgeNormal = new Vec(-segY, segX).normalize();
            dx = edgeNormal.x;
            dy = edgeNormal.y;
            distSq = 1f;
        }

        float dist = (float) Math.sqrt(distSq);
        if (dist >= radius && !sweptAcrossSpring) return;

        Vec normal = new Vec(dx / dist, dy / dist);
        float overlap = radius - dist;

        float invMassV = 1f / Math.max(vertex.getMass(), 0.0001f);
        float invMassA = a.getIsLocked() ? 0f : 1f / Math.max(a.getMass(), 0.0001f);
        float invMassB = b.getIsLocked() ? 0f : 1f / Math.max(b.getMass(), 0.0001f);
        float totalInvMass = invMassV + invMassA + invMassB;
        if (totalInvMass <= 0f) return;

        float correctionRatio = overlap / totalInvMass;
        vertex.addPosition(normal.getCopy().scalarMult(correctionRatio * invMassV));
        if (!a.getIsLocked()) a.addPosition(normal.getCopy().scalarMult(-correctionRatio * invMassA));
        if (!b.getIsLocked()) b.addPosition(normal.getCopy().scalarMult(-correctionRatio * invMassB));

        Vec vVel = vertex.getVelocity() != null ? vertex.getVelocity().getCopy() : new Vec(0f, 0f);
        Vec aVel = a.getVelocity() != null ? a.getVelocity().getCopy() : new Vec(0f, 0f);
        Vec bVel = b.getVelocity() != null ? b.getVelocity().getCopy() : new Vec(0f, 0f);

        Vec contactVel = aVel.scalarMult(1f - t).add(bVel.scalarMult(t));
        Vec relVel = vVel.getCopy().sub(contactVel);
        float sepVel = relVel.dot(normal);
        if (sepVel > 0f) return;

        float restitution = 1f;
        float effectiveInvMass = invMassV + invMassA * (1f - t) + invMassB * t;
        if (effectiveInvMass <= 0f) return;

        float impulseMag = -(1f + restitution) * sepVel / effectiveInvMass;
        Vec impulse = normal.getCopy().scalarMult(impulseMag);
        Vec vertexImpulse = impulse.getCopy().scalarMult(invMassV);
        Vec aImpulse = impulse.getCopy().scalarMult(-invMassA * (1f - t));
        Vec bImpulse = impulse.getCopy().scalarMult(-invMassB * t);

        vVel.add(vertexImpulse);
        vertex.setVelocity(vVel);
        vertex.addForce(new Force(vertexImpulse.getCopy()));

        if (!a.getIsLocked()) {
            a.addVelocity(aImpulse);
            a.addForce(new Force(aImpulse.getCopy()));
        }
        if (!b.getIsLocked()) {
            b.addVelocity(bImpulse);
            b.addForce(new Force(bImpulse.getCopy()));
        }
    }
    
    public void readJsonSettings(){
        try {
            // Read the full file content as a single String
            String jsonContent = Files.readString(settingsFilePath);

            // extract individual values and load them into the actual values
            this.bounds.setW(Float.parseFloat(extractValue(jsonContent, "width")));
            this.bounds.setH(Float.parseFloat(extractValue(jsonContent, "height")));
            this.doGravity = extractValue(jsonContent, "doGravity").equals("true");
            this.gravityStrength = Float.parseFloat(extractValue(jsonContent, "gravityStrength"));
            this.doAirReistance = extractValue(jsonContent, "doAirResistance").equals("true");
            this.airDensity = Float.parseFloat(extractValue(jsonContent, "airDensity"));
            this.gridSegmentsX = Integer.parseInt(extractValue(jsonContent, "gridSegmentsX"));
            this.gridSegmentsY = Integer.parseInt(extractValue(jsonContent, "gridSegmentsY"));

            String e = extractValue(jsonContent, "edgeBehaviour");
            switch (e) {
                case "loop" -> this.edgeBehaviour = EdgeBehaviour.Loop;
                case "none" -> this.edgeBehaviour = EdgeBehaviour.None;
                case "wall" -> this.edgeBehaviour = EdgeBehaviour.Wall;
            }

            System.out.println("Loaded Json: " + jsonContent);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void saveJsonSettings(){
        String edgeBehaviourValue;

        switch (this.edgeBehaviour) {
            case Loop -> edgeBehaviourValue = "loop";
            case None -> edgeBehaviourValue = "none";
            default -> edgeBehaviourValue = "wall";
        }

        String jsonContent = "{\n" +
                "  \"width\": " + (int) this.bounds.w + ",\n" +
                "  \"height\": " + (int) this.bounds.h + ",\n" +
                "  \"doGravity\": " + this.doGravity + ",\n" +
                "  \"gravityStrength\": " + this.gravityStrength + ",\n" +
                "  \"doAirResistance\": " + this.doAirReistance + ",\n" +
                "  \"airDensity\": " + this.airDensity + ",\n" +
                "  \"edgeBehaviour\": \"" + edgeBehaviourValue + "\"\n" +
                "  \"gridSegmentsX\": \"" + this.gridSegmentsX + "\"\n" +
                "  \"gridSegmentsY\": \"" + this.gridSegmentsY + "\"\n" +
                "}";

        try {
            Files.writeString(settingsFilePath, jsonContent);
        } catch (IOException e) {
            e.printStackTrace();
        }
    } 
    
    private static String extractValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int keyIndex = json.indexOf(searchKey);
        
        if (keyIndex == -1) return null;

        // Advance index past the key name and the trailing colon
        int valueStartIndex = keyIndex + searchKey.length();
        
        // Find where the value segment ends (at the next comma or closing bracket)
        int valueEndIndex = json.indexOf(",", valueStartIndex);
        if (valueEndIndex == -1) {
            valueEndIndex = json.indexOf("}", valueStartIndex);
        }

        // Clean up formatting spaces, quotes, and newlines
        String value = json.substring(valueStartIndex, valueEndIndex).trim();
        return value.replace("\"", "");
    }
}