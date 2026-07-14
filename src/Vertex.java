import java.util.ArrayList;

public class Vertex {
    private float x;
    private float y;
    private Vec velocity;
    private Vec acceleration;
    private boolean isLocked;
    private final float mass;
    private boolean doesCollisions = true;
    private Vec totalAppliedForce = new Vec(0, 0);
    public int colGridX = 0;
    public int colGridY = 0;
    public static ArrayList<Vertex> vertecies = new ArrayList<>();
    public static ArrayList<ArrayList<ArrayList<Vertex>>> colisionGrid = new ArrayList<>();

    public Vertex(float x, float y, float mass, boolean isLocked){
        this.x = x;
        this.y = y;
        this.mass = mass;
        this.velocity = new Vec(0, 0);
        this.acceleration = new Vec(0, 0);
        this.isLocked = isLocked;
        this.doesCollisions = true;
        vertecies.add(this);
        this.registerToGrid();
    }
    public Vertex(float x, float y, float xVelocity, float yVelocity, float mass, boolean isLocked){
        this.x = x;
        this.y = y;
        this.mass = mass;
        this.velocity = new Vec(xVelocity, yVelocity);
        this.acceleration = new Vec(0, 0);
        this.isLocked = isLocked;
        this.doesCollisions = true;
        vertecies.add(this);
        this.registerToGrid();
    }
    public Vertex(float x, float y, Vec velocity, float mass, boolean isLocked){
        this.x = x;
        this.y = y;
        this.mass = mass;
        this.velocity = velocity;
        this.acceleration = new Vec(0, 0);
        this.isLocked = isLocked;
        this.doesCollisions = true;
        vertecies.add(this);
        this.registerToGrid();
    }
    public Vertex(float x, float y, float xVelocity, float yVelocity, float xAcceleration, float yAcceleration, float mass, boolean isLocked){
        this.x = x;
        this.y = y;
        this.mass = mass;
        this.velocity = new Vec(xVelocity, yVelocity);
        this.acceleration = new Vec(xAcceleration, yAcceleration);
        this.isLocked = isLocked;
        this.doesCollisions = true;
        vertecies.add(this);
        this.registerToGrid();
    }
    public Vertex(float x, float y, Vec velocity, Vec acceleration, float mass, boolean isLocked){
        this.x = x;
        this.y = y;
        this.mass = mass;
        this.velocity = velocity;
        this.acceleration = acceleration;
        this.isLocked = isLocked;
        this.doesCollisions = true;
        vertecies.add(this);
        this.registerToGrid();
    }

    private void registerToGrid() {
        try {
            if (Vertex.colisionGrid != null && Vertex.colisionGrid.size() > 0 && PhysicsWorld.cellW > 0 && PhysicsWorld.cellH > 0) {
                int newColX = (int) Math.floor(this.x / PhysicsWorld.cellW);
                int newColY = (int) Math.floor(this.y / PhysicsWorld.cellH);

                newColX = Math.max(0, Math.min(newColX, Vertex.colisionGrid.size() - 1));
                newColY = Math.max(0, Math.min(newColY, Vertex.colisionGrid.get(0).size() - 1));

                Vertex.colisionGrid.get(newColX).get(newColY).add(this);
                this.colGridX = newColX;
                this.colGridY = newColY;
            }
        } catch (Exception ignored) {}
    }

    public float getMass(){
        return this.mass;
    }
    public void lock(){
        this.isLocked = true;
    }
    public void unlock(){
        this.isLocked = false;
    }
    public void toggleLock(){
        this.isLocked = !this.isLocked;
    }
    public boolean getIsLocked(){
        return this.isLocked;
    }

    public float getX(){
        return this.x;
    }
    public void setX(float x){
        this.x = x;
    }
    public float getY(){
        return this.y;
    }
    public void setY(float y){
        this.y = y;
    }
    public Vec getVelocity(){
        return this.velocity;
    }
    public void setVelocity(Vec velocity){
        this.velocity = velocity;
    }
    public float getVelocityX(){
        return this.velocity != null ? this.velocity.x : 0.0f;
    }
    public void setVelocityX(float xVelocity){
        if (this.velocity == null) {
            this.velocity = new Vec(xVelocity, 0.0f);
        } else {
            this.velocity.x = xVelocity;
        }
    }
    public float getVelocityY(){
        return this.velocity != null ? this.velocity.y : 0.0f;
    }
    public void setVelocityY(float yVelocity){
        if (this.velocity == null) {
            this.velocity = new Vec(0.0f, yVelocity);
        } else {
            this.velocity.y = yVelocity;
        }
    }
    public Vec getAcceleration(){
        return this.acceleration;
    }
    public void setAcceleration(Vec acceleration){
        this.acceleration = acceleration;
    }
    public float getAccelerationX(){
        return this.acceleration != null ? this.acceleration.x : 0.0f;
    }
    public void setAccelerationX(float xAcceleration){
        if (this.acceleration == null) {
            this.acceleration = new Vec(xAcceleration, 0.0f);
        } else {
            this.acceleration.x = xAcceleration;
        }
    }
    public float getAccelerationY(){
        return this.acceleration != null ? this.acceleration.y : 0.0f;
    }
    public void setAccelerationY(float yAcceleration){
        if (this.acceleration == null) {
            this.acceleration = new Vec(0.0f, yAcceleration);
        } else {
            this.acceleration.y = yAcceleration;
        }
    }
    public Vec getTotalForceApplied(){
        return this.totalAppliedForce;
    }
    public boolean getDoesCollisions(){
        return this.doesCollisions;
    }
    public void setDoesCollisions(boolean doesCollisions){
        this.doesCollisions = doesCollisions;
    }
    public void setTotalForceApplied(Vec totalForceApplied){
        this.totalAppliedForce = totalForceApplied;
    }

    public void addPosition(float x, float y){
        this.x += x;
        this.y += y;
    }
    public void addPosition(Vec position){
        if (position != null) {
            this.x += position.x;
            this.y += position.y;
        }
    }
    public void subtractPosition(float x, float y){
        this.x -= x;
        this.y -= y;
    }
    public void subtractPosition(Vec position){
        if (position != null) {
            this.x -= position.x;
            this.y -= position.y;
        }
    }
    public void addVelocity(float x, float y){
        if (this.velocity == null) {
            this.velocity = new Vec(x, y);
        } else {
            this.velocity.add(x, y);
        }
    }
    public void addVelocity(Vec velocity){
        if (velocity != null) {
            if (this.velocity == null) {
                this.velocity = velocity.getCopy();
            } else {
                this.velocity.add(velocity);
            }
        }
    }
    public void subtractVelocity(float x, float y){
        if (this.velocity == null) {
            this.velocity = new Vec(-x, -y);
        } else {
            this.velocity.sub(x, y);
        }
    }
    public void subtractVelocity(Vec velocity){
        if (velocity != null) {
            if (this.velocity == null) {
                this.velocity = new Vec(-velocity.x, -velocity.y);
            } else {
                this.velocity.sub(velocity);
            }
        }
    }
    public void addAcceleration(float x, float y){
        if (this.acceleration == null) {
            this.acceleration = new Vec(x, y);
        } else {
            this.acceleration.add(x, y);
        }
    }
    public void addAcceleration(Vec acceleration){
        if (acceleration != null) {
            if (this.acceleration == null) {
                this.acceleration = acceleration.getCopy();
            } else {
                this.acceleration.add(acceleration);
            }
        }
    }
    public void subtractAcceleration(float x, float y){
        if (this.acceleration == null) {
            this.acceleration = new Vec(-x, -y);
        } else {
            this.acceleration.sub(x, y);
        }
    }
    public void subtractAcceleration(Vec acceleration){
        if (acceleration != null) {
            if (this.acceleration == null) {
                this.acceleration = new Vec(-acceleration.x, -acceleration.y);
            } else {
                this.acceleration.sub(acceleration);
            }
        }
    }

    public void addForce(Force force){
        totalAppliedForce.add(force.getVector());
    }

    public void update(float timeStep){
        float effectiveMass = Math.max(this.mass, 0.0001f);
        Vec netAcceleration = totalAppliedForce.scalarDiv(effectiveMass);

        if (!this.isLocked) {
            this.velocity.add(netAcceleration.getCopy().scalarMult(timeStep));
            this.x += this.velocity.x * timeStep;
            this.y += this.velocity.y * timeStep;
        }

        this.acceleration = netAcceleration;
        totalAppliedForce = new Vec(0, 0);
    }
}
