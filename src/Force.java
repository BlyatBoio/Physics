public class Force {
    private Vec vector;
    private float angle;
    private float magnitude;

    public Force(Vec vector){
        this.vector = vector;
        this.magnitude = (float) this.vector.mag();
        this.angle = (float) this.vector.atan2();
    }

    public Force(float x, float y){
        this.vector = new Vec(x, y);
        this.magnitude = (float) this.vector.mag();
        this.angle = (float) this.vector.atan2();
    }

    public Force(float angle, float magnitude, boolean isPolar){
        this.angle = angle;
        this.magnitude = magnitude;
        this.vector = new Vec(
            (float) (magnitude * Math.cos(angle)),
            (float) (magnitude * Math.sin(angle))
        );
    }

    public Vec getVector(){
        return this.vector;
    }

    public void setVector(Vec vector){
        this.vector = vector;
        this.magnitude = (float) this.vector.mag();
        this.angle = (float) this.vector.atan2();
    }

    public float getX(){
        return this.vector != null ? this.vector.x : 0.0f;
    }

    public void setX(float x){
        if (this.vector == null) {
            this.vector = new Vec(x, 0.0f);
        } else {
            this.vector.x = x;
        }
        this.magnitude = (float) this.vector.mag();
        this.angle = (float) this.vector.atan2();
    }

    public float getY(){
        return this.vector != null ? this.vector.y : 0.0f;
    }

    public void setY(float y){
        if (this.vector == null) {
            this.vector = new Vec(0.0f, y);
        } else {
            this.vector.y = y;
        }
        this.magnitude = (float) this.vector.mag();
        this.angle = (float) this.vector.atan2();
    }

    public float getAngle(){
        return this.angle;
    }

    public void setAngle(float angle){
        this.angle = angle;
        this.vector = new Vec(
            (float) (this.magnitude * Math.cos(angle)),
            (float) (this.magnitude * Math.sin(angle))
        );
    }

    public float getMagnitude(){
        return this.magnitude;
    }

    public void setMagnitude(float magnitude){
        this.magnitude = magnitude;
        this.vector = new Vec(
            (float) (magnitude * Math.cos(this.angle)),
            (float) (magnitude * Math.sin(this.angle))
        );
    }
}
