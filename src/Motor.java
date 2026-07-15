import java.util.ArrayList;

public class Motor {
    private final Vertex vertex;
    private final float torque;
    private ArrayList<Vertex> connectedVertecies;
    public static ArrayList<Motor> motors = new ArrayList<>();

    public Motor(Vertex vertex, float torque){
        this.vertex = vertex;
        this.torque = torque;
        this.connectedVertecies = new ArrayList<>();
        motors.add(this);
    }

    public Vertex getVertex(){
        return this.vertex;
    }

    public float getTorque(){
        return this.torque;
    }

    public void addConnectedVertex(Vertex connectedVertex){
        if (connectedVertex == null || this.connectedVertecies.contains(connectedVertex)) return;
        this.connectedVertecies.add(connectedVertex);
    }

    public void update(){
        if (this.vertex == null) return;

        for (Vertex v : this.connectedVertecies) {
            if (v == null || v == this.vertex || !Vertex.vertecies.contains(v)) continue;

            float dx = v.getX() - this.vertex.getX();
            float dy = v.getY() - this.vertex.getY();
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            if (distance <= 0.0001f) continue;

            float forceMagnitude = this.torque / distance;
            float tangentX = this.torque >= 0f ? -dy / distance : dy / distance;
            float tangentY = this.torque >= 0f ? dx / distance : -dx / distance;

            v.addForce(new Force(tangentX * forceMagnitude * 5, tangentY * forceMagnitude * 5));
        }
    }

    public boolean isOrphaned(){
        return this.vertex == null || !Vertex.vertecies.contains(this.vertex);
    }

    public void removeOrphanedConnectedVertices(){
        ArrayList<Vertex> verticesToRemove = new ArrayList<>();
        for (Vertex v : this.connectedVertecies) {
            if (v == null || !Vertex.vertecies.contains(v)) verticesToRemove.add(v);
        }
        this.connectedVertecies.removeAll(verticesToRemove);
    }
}
