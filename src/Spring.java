import java.util.ArrayList;

public class Spring {
    public Vertex v1;
    public Vertex v2;
    private float springForce;
    private float restingLength;
    private float damping = 0.75f;
    private boolean doesCollisions = true;
    public static ArrayList<Spring> springs = new ArrayList<>();

    public Spring(Vertex v1, Vertex v2, float springForce){
        this.v1 = v1;
        this.v2 = v2;
        this.springForce = springForce;
        this.restingLength = (float) Math.sqrt((v1.getX()-v2.getX())*(v1.getX()-v2.getX()) + (v1.getY()-v2.getY())*(v1.getY()-v2.getY()));
        this.doesCollisions = true;
        springs.add(this);
    }
    public Spring(Vertex v1, Vertex v2, float springForce, float restingLength){
        this.v1 = v1;
        this.v2 = v2;
        this.springForce = springForce;
        this.restingLength = restingLength;
        this.doesCollisions = true;
        springs.add(this);
    }

    public void update(){
        if (v1 == null || v2 == null) return;

        // vector from v2 to v1
        float dx = v1.getX() - v2.getX();
        float dy = v1.getY() - v2.getY();
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dist <= 0.0001f) return; // avoid division by zero

        float displacement = dist - this.restingLength; // positive if stretched

        // Hooke's law: F = -k * x
        float forceMag = -this.springForce * displacement;

        // unit vector from v2 to v1
        float ux = dx / dist;
        float uy = dy / dist;

        // relative velocity along spring direction
        float v1vx = v1.getVelocity() != null ? v1.getVelocity().x : 0f;
        float v1vy = v1.getVelocity() != null ? v1.getVelocity().y : 0f;
        float v2vx = v2.getVelocity() != null ? v2.getVelocity().x : 0f;
        float v2vy = v2.getVelocity() != null ? v2.getVelocity().y : 0f;

        float relVelAlongU = (v1vx - v2vx) * ux + (v1vy - v2vy) * uy;
        float dampMag = -this.damping * relVelAlongU * this.springForce;

        // total force magnitude along u (spring + damping)
        float totalMag = forceMag + dampMag;

        // half force applied to each vertex (opposite directions)
        Vec half = new Vec(ux * totalMag * 0.5f, uy * totalMag * 0.5f);
        v1.addForce(new Force(half));
        v2.addForce(new Force(new Vec(-half.x, -half.y)));
    }

    public void setDamping(float damping){
        this.damping = damping;
    }
    public boolean getDoesCollisions(){
        return this.doesCollisions;
    }

    public boolean isOrphaned(){
        return !Vertex.vertecies.contains(v1) || !Vertex.vertecies.contains(v2);
    }
    public void setDoesCollisions(boolean doesCollisions){
        this.doesCollisions = doesCollisions;
    }
}
